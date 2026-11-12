# ADR 03: Server-side sessions rather than JWT

**Status:** Accepted · **Date:** 2026-11-12

**Context:** Disabling an account must end its access immediately (FR-09, SR-13).

**Decision:** Use Spring Security server-side sessions with HttpOnly, Secure, SameSite cookies.

**Consequences:** Because the server holds the session, deleting it cuts the user off instantly, which disabling accounts requires. A JWT would stay valid until it expires, even after the account is disabled. The downside is that the server must store every session, which is fine for a single-instance prototype.

**Principle:** Fail-safe defaults won over stateless scalability.