# ADR 04: Tenancy model

**Status:** Accepted · **Date:** 2026-11-12

**Context:** All client organisations will share one database. Due to this the app needs to keep each client's data apart. Client users belong to their own organisation but Northbridge staff work across different clients, so one rule can't fit every role.

**Decision:** Every client-owned record will carry an org_id, and access is decided per role:
- Client user can only see cases where case.org_id = user.org_id.
- Security analyst can only see cases assigned to them.
- Case manager can see all cases.
- Auditor/admin can audit events and user accounts only, no case notes or evidence involved.

**Reasoning:** Tagging every record with org_id means each query can be filtered by organisation. So a client can never receive another client's data even if a check is missed somewhere else (defense in depth). Per-role rules gives each user only the cases their job needs. The downside is that case managers can see every clients cases. this cannot be restricted without preventing them from doing their job, so every case view needs to audited instead to prevent misuse of the application (MC-13).

**Principle:** Least privilege won over simplicity. per-role rules are more work than one shared rule but it allows each user to see only what they need to.