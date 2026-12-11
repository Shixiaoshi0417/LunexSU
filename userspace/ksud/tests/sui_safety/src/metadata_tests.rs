use crate::metadata::{identity, matching_pids, restart_changed};
use std::{cell::RefCell, fs, path::Path};

fn process(root: &Path, pid: i32, uid: u32, name: &str, start: u64) {
    let dir = root.join(pid.to_string());
    fs::create_dir_all(&dir).unwrap();
    fs::write(
        dir.join("status"),
        format!("Name:\tx\nUid:\t{uid}\t{uid}\t{uid}\t{uid}\n"),
    )
    .unwrap();
    fs::write(dir.join("cmdline"), format!("{name}\0--arg\0")).unwrap();
    let fields: Vec<String> = (3..=21).map(|n| n.to_string()).collect();
    fs::write(
        dir.join("stat"),
        format!("{pid} (com name) S {} {start} 0 0\n", fields[1..].join(" ")),
    )
    .unwrap();
}

#[test]
fn identity_rejects_unsafe_targets() {
    assert_eq!(
        identity("SystemUI\n10123\ncom.android.systemui\n"),
        Some((10123, "com.android.systemui".to_owned()))
    );
    for bad in [
        "x\n\ncom.android.systemui\n",
        "x\n10a\ncom.android.systemui\n",
        "x\n1000\nsystem_server\n",
        "x\n0\ninit\n",
        "x\n0\nzygote64\n",
        "x\n10123\n\n",
        "x\n10123\n",
    ] {
        assert_eq!(identity(bad), None, "{bad:?}");
    }
}

#[test]
fn matches_uid_name_and_stable_start_time_only() {
    let dir = tempfile::tempdir().unwrap();
    process(dir.path(), 100, 10123, "com.android.systemui", 7);
    process(dir.path(), 101, 10124, "com.android.systemui", 7);
    process(dir.path(), 102, 10123, "com.android.systemui:other", 7);
    fs::create_dir(dir.path().join("self")).unwrap();
    assert_eq!(
        matching_pids(dir.path(), 10123, "com.android.systemui"),
        vec![100]
    );
}

#[test]
fn restarts_only_changed_metadata_and_waits_for_new_process() {
    let dir = tempfile::tempdir().unwrap();
    process(dir.path(), 200, 10123, "com.android.systemui", 1);
    process(dir.path(), 300, 1000, "com.android.settings", 1);
    let ui = Some("SystemUI\n10123\ncom.android.systemui\n".to_owned());
    let settings = Some("Settings\n1000\ncom.android.settings\n".to_owned());
    let killed = RefCell::new(Vec::new());
    let changed = restart_changed(
        dir.path(),
        &[None, settings.clone()],
        &[ui.clone(), settings.clone()],
        |pid| {
            killed.borrow_mut().push(pid);
            true
        },
        || panic!("process was present"),
    );
    assert!(changed);
    assert_eq!(*killed.borrow(), vec![200]);

    let mut sleeps = 0;
    assert!(!restart_changed(
        dir.path(),
        &[ui.clone()],
        &[ui.clone()],
        |_| panic!("unchanged"),
        || ()
    ));
    let missing = Some("SystemUI\n10999\ncom.android.systemui\n".to_owned());
    assert!(restart_changed(
        dir.path(),
        &[ui],
        &[missing],
        |pid| pid == 200,
        || sleeps += 1
    ));
    assert_eq!(sleeps, 10);
}
