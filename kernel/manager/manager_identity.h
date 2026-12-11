#ifndef __KSU_H_MANAGER_IDENTITY
#define __KSU_H_MANAGER_IDENTITY

#include <linux/cred.h>
#include <linux/types.h>
#include "manager/superkey.h"

#define KSU_INVALID_APPID ((uid_t) - 1)
#define KSU_PER_USER_RANGE 100000

#ifdef CONFIG_KSU_DISABLE_MANAGER
static inline bool ksu_is_manager_appid_valid()
{
    return true;
}

static inline bool is_manager()
{
    return current_uid().val == 0;
}

static inline bool is_uid_manager(uid_t uid)
{
    return uid == 0;
}

static inline bool is_uid_manager_candidate(uid_t uid)
{
    return uid == 0;
}

static inline uid_t ksu_get_manager_appid()
{
    return 0;
}

static inline void ksu_set_manager_appid(uid_t appid)
{
    (void)appid;
}

static inline void ksu_invalidate_manager_uid()
{
}
#else
extern uid_t ksu_manager_appid; // DO NOT DIRECT USE

static inline bool ksu_is_manager_appid_valid()
{
    return READ_ONCE(ksu_manager_appid) != KSU_INVALID_APPID;
}

static inline bool is_manager()
{
    return unlikely(READ_ONCE(ksu_manager_appid) == current_uid().val % KSU_PER_USER_RANGE) &&
           ksu_superkey_authorized(current_uid().val);
}

/* Candidate identity is package/certificate checked, but conveys no management permission. */
static inline bool is_uid_manager_candidate(uid_t uid)
{
    return unlikely(READ_ONCE(ksu_manager_appid) == uid % KSU_PER_USER_RANGE);
}

static inline bool is_uid_manager(uid_t uid)
{
    return is_uid_manager_candidate(uid) && ksu_superkey_authorized(uid);
}

static inline uid_t ksu_get_manager_appid()
{
    return READ_ONCE(ksu_manager_appid);
}

/*
 * Publish a new Manager appid. The appid is invalidated before the superkey
 * session is revoked so no caller can pair the old authentication with the
 * new identity. Callers serialize through ksu_set_manager_appid().
 */
static inline void ksu_store_manager_appid(uid_t appid)
{
    WRITE_ONCE(ksu_manager_appid, KSU_INVALID_APPID);
    ksu_superkey_revoke();
    WRITE_ONCE(ksu_manager_appid, appid);
}

void ksu_set_manager_appid(uid_t appid);

static inline void ksu_invalidate_manager_uid()
{
    ksu_set_manager_appid(KSU_INVALID_APPID);
    /* Also drop a stale superkey session when the appid was already invalid. */
    ksu_superkey_revoke();
}
#endif

#endif // __KSU_H_MANAGER_IDENTITY
