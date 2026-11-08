# ADR-0001: Use Spring Boot with Spring Security

- Status: Accepted
- Date: 2026-11-08
- Decider: [your name]

## Context
CaseVault is a multi-tenant web app that stores sensitive incident
evidence. It needs login and sessions, role- and organisation-based
access control, CSRF protection, input validation, database access
and simple web pages. I know Java at a beginner level and have about
three weeks of build time. The brief forbids writing my own
cryptography and encourages established libraries.

Options considered:
1. Plain Jakarta servlets, writing the security code myself
2. Spring Boot with Spring Security
3. A lighter framework such as Javalin

## Decision
Use Spring Boot 4 on Java 25, with Spring Security for login,
sessions, CSRF and password hashing, Spring Data JPA for database
access, and Thymeleaf for server-rendered pages.

## Consequences
Positive:
- Secure defaults out of the box: CSRF tokens, a new session ID at
  login, security headers, BCrypt/Argon2 password encoders, and
  Thymeleaf auto-escaping against XSS.
- JPA uses parameterised queries, reducing SQL injection risk (CWE-89).
- Well documented and matches the module's Java examples.

Negative and how I manage them:
- Steep learning curve, and auto-configuration can hide what happens.
  Mitigation: prove security behaviour with tests, not assumptions.
- A large dependency tree widens the supply-chain attack surface.
  Mitigation: OWASP Dependency-Check and a supported Spring Boot version.
- Misconfiguration (e.g. accidentally disabling CSRF) is still possible.
  Mitigation: code review checklist on every pull request.

## Principles
Secure by default and economy of mechanism (reuse a vetted mechanism)
won over having full control of every line of security code.

## Related
- Requirements: SR-01 (passwords), SR-02 (authorisation)
- Lectures: Week 1 (secure by default), Week 4 (vetted libraries)