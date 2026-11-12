# ADR 02: Layered monolith rather than microservices

**Status:** Accepted · **Date:** 2026-11-12

**Context:** Every request needs tenant and role checks. Microservices would add many trust boundaries to defend.

**Decision:** One Spring Boot app in four layers, with all authorisation in the service layer (AccessPolicy).

**Consequences:** Keeping the organisation and role check in one place means every request goes through it and nothing can bypass it. Avoiding microservices also avoids securing the network connections between them. The downside is that a break-in affects the whole app, so the container runs as non-root and read-only to limit the damage.

**Principle:** Complete mediation and economy of mechanism won over a smaller blast radius.