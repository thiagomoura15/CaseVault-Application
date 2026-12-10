# CaseVault Architecture

CaseVault is a layered Spring Boot monolith. one application that is split into four layers and each with its own security job.

![CaseVault architecture](casevault-arch.drawio.png)

## Layers

- **Security filter chain:** checks login, manages sessions and rejects requests without a valid CSRF token before any application code runs.
- **Controllers:** translate HTTP into Java only. Form input is bound to DTOs (Data Transfer Object - holds only the fields a user is allowed to input on a form) and validated. Then if a script does somehow get through the output is escaped with `th:text`.
- **Services:** hold the business rules like client can only see their own org's cases, an analyst can only work on cases assigned to them, etc. AccessPolicy checks organisation, role and case assignment on every request.
- **Repositories:** fetch data using parameterised queries to prevent SQL injection, list and search queries are filtered by organisation and single case lookups are checked by AccessPolicy.

## Trust boundaries

- **Internet boundary:** between users browsers and the application. All input crossing is untrusted. A reverse proxy (Caddy) for HTTPS (planned not yet implemented).
- **Internal network boundary:** between the application and its data stores. PostgreSQL, the evidence file store and the logs will never be exposed to the internet.

The application container runs as a non-root user, incase a attacker breaks into app they will have much less power as they will be a limited user, compared to a container ran as roog giving the attacker a powerful admin account with more access. With a read-only file system, which reduces the bigger blast radius from choosing monolith (ADR-02).

## Security controls by layer

| Control | Layer | Req |
|---|---|---|
| Login, CSRF tokens, session protection | Security filter chain | SR-01, SR-08, SR-09 |
| Input validation and DTOs | Controller | SR-09, SR-10 |
| AccessPolicy checks | Service | SR-02, SR-06 |
| Upload type and size checks | Service | SR-03 |
| List and search queries filtered by organisation | Repository | SR-02 |
| Generic error pages | GlobalErrorHandler | SR-11 |
| Audit events | AuditService | SR-05 |
| Ending sessions when an account is disabled | AdminService and session registry | SR-13 |

