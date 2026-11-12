# ADR 01: Use Java and Spring Boot

**Status:** Accepted · **Date:** 2026-11-12

**Context:** CaseVault needs secure login, sessions, CSRF protection and safe database access, and must not use home-made crypto.

**Decision:** Use Java with Spring Boot, Spring Security, Spring Data JPA and Thymeleaf.

**Consequences:** Login, sessions and CSRF protection are easy to get wrong if written by hand. So using Spring Security which is already tested and secure-by-default controls will lower that risk. The downside is there are many third-party libraries, any of which could have a vulnerability. So Dependency-Check scans them in CI.

**Principle:** Economy of mechanism: less custom security code means less to get wrong.