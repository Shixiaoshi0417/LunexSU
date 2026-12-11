//! Restart SystemUI/Settings after Sui rewrites their package metadata.
//!
//! The Zygisk companion classifies a process when it specializes, so a process
//! that forked before its metadata file existed or changed is never injected.
//! This mirrors the vendored `service.sh` `refresh_metadata()` behaviour for the
//! managed launch path, which does not run vendor scripts.
use std::{fs, path::Path, thread, time::Duration};

pub const FILES: [&str; 2] = ["system_ui", "settings"];
const MAX_METADATA: u64 = 4096;
/// Seconds to wait for the new process to appear (matches `service.sh`).
const NEW_PROCESS_WAIT: u32 = 10;

pub fn read(dir: &Path, name: &str) -> Option<String> {
    let path = dir.join(name);
    let meta = fs::symlink_metadata(&path).ok()?;
    if !meta.is_file() || meta.len() > MAX_METADATA {
        return None;
    }
    fs::read_to_string(path).ok()
}

/// Returns `(uid, process name)` from metadata lines 2 and 3, refusing
/// identities that must never be killed.
pub fn identity(metadata: &str) -> Option<(u32, String)> {
    let mut lines = metadata.lines().skip(1);
    let uid = lines.next()?.trim();
    let name = lines.next()?.trim();
    if uid.is_empty() || !uid.bytes().all(|b| b.is_ascii_digit()) {
        return None;
    }
    let uid = uid.parse().ok()?;
    if name.is_empty()
        || name == "init"
        || name == "system_server"
        || name.starts_with("zygote")
        || name.contains('/')
    {
        return None;
    }
    Some((uid, name.to_owned()))
}

fn process_uid(proc_root: &Path, pid: &str) -> Option<u32> {
    let status = fs::read_to_string(proc_root.join(pid).join("status")).ok()?;
    status
        .lines()
        .find_map(|line| line.strip_prefix("Uid:"))?
        .split_whitespace()
        .next()?
        .parse()
        .ok()
}

fn process_name(proc_root: &Path, pid: &str) -> Option<String> {
    let cmdline = fs::read(proc_root.join(pid).join("cmdline")).ok()?;
    let first = cmdline.split(|b| *b == 0).next()?;
    String::from_utf8(first.to_vec()).ok()
}

fn start_time(proc_root: &Path, pid: &str) -> Option<String> {
    let stat = fs::read_to_string(proc_root.join(pid).join("stat")).ok()?;
    // Field 22 counted after the parenthesised command name, which may contain spaces.
    let rest = &stat[stat.rfind(')')? + 1..];
    rest.split_whitespace().nth(19).map(str::to_owned)
}

/// Pids whose real UID and process name match, with a start time that stayed
/// stable across the checks (so a recycled pid is not killed).
pub fn matching_pids(proc_root: &Path, uid: u32, name: &str) -> Vec<i32> {
    let Ok(entries) = fs::read_dir(proc_root) else {
        return Vec::new();
    };
    let mut pids = Vec::new();
    for entry in entries.flatten() {
        let file_name = entry.file_name();
        let Some(pid) = file_name.to_str() else {
            continue;
        };
        let Ok(number) = pid.parse::<i32>() else {
            continue;
        };
        let Some(before) = start_time(proc_root, pid) else {
            continue;
        };
        if process_uid(proc_root, pid) == Some(uid)
            && process_name(proc_root, pid).as_deref() == Some(name)
            && start_time(proc_root, pid).as_deref() == Some(before.as_str())
        {
            pids.push(number);
        }
    }
    pids
}

fn kill_once(proc_root: &Path, uid: u32, name: &str, kill: &mut impl FnMut(i32) -> bool) -> bool {
    let mut killed = false;
    for pid in matching_pids(proc_root, uid, name) {
        if kill(pid) {
            log::info!("Sui metadata changed, restarting {name} (uid {uid}, pid {pid})");
            killed = true;
        }
    }
    killed
}

fn restart(
    proc_root: &Path,
    metadata: &str,
    wait: u32,
    kill: &mut impl FnMut(i32) -> bool,
    sleep: &mut impl FnMut(),
) {
    let Some((uid, name)) = identity(metadata) else {
        return;
    };
    let mut attempt = 0;
    while !kill_once(proc_root, uid, &name, kill) && attempt < wait {
        attempt += 1;
        sleep();
    }
}

/// Restart processes whose metadata changed between `old` and `new`.
/// Returns true when any metadata changed.
pub fn restart_changed(
    proc_root: &Path,
    old: &[Option<String>],
    new: &[Option<String>],
    mut kill: impl FnMut(i32) -> bool,
    mut sleep: impl FnMut(),
) -> bool {
    let mut changed = false;
    for (old, new) in old.iter().zip(new) {
        if old == new {
            continue;
        }
        changed = true;
        let old_identity = old.as_deref().and_then(identity);
        let new_text = new.as_deref().unwrap_or_default();
        if let Some(old) = old.as_deref()
            && old_identity != identity(new_text)
        {
            restart(proc_root, old, 0, &mut kill, &mut sleep);
        }
        restart(proc_root, new_text, NEW_PROCESS_WAIT, &mut kill, &mut sleep);
    }
    changed
}

pub fn snapshot(dir: &Path) -> Vec<Option<String>> {
    FILES.iter().map(|name| read(dir, name)).collect()
}

pub fn restart_changed_system(dir: &Path, old: &[Option<String>]) -> bool {
    let new = snapshot(dir);
    restart_changed(
        Path::new("/proc"),
        old,
        &new,
        |pid| unsafe { libc::kill(pid, libc::SIGKILL) == 0 },
        || thread::sleep(Duration::from_secs(1)),
    )
}
