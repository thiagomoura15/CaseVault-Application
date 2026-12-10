# CaseVault

CaseVault is a secure case-management and evidence-sharing web app for Northbridge Cyber Response, a fictional incident-response company. Users can only see cases that belong to their own organisation and role.

Built for CYS22301 Software and Platform Security. All data is synthetic.

**Submitted version:** tag `v1.0.0`

## Tech stack

Java 25, Spring Boot 4.1.2, Spring Security, Thymeleaf, PostgreSQL 17, Docker, GitHub Actions.

## How to run (Docker)

1. Install Docker Desktop.
2. Copy the settings file and replace each `change-me` with your own random password:
   ```bash
   cp .env.example .env
   ```
3. Start the app:
   ```bash
   docker compose up -d --build
   ```
4. Open http://localhost:8080.

To stop: `docker compose down`

## Test users

All users have the password set as `SEED_PASSWORD` in `.env`.

| Username | Role |
|---|---|
| `client.knox` | Client (Knox Ltd) |
| `client.ldx` | Client (LDX Industries) |
| `analyst1` | Analyst |
| `manager1` | Case manager |
| `auditor1` | Auditor |

## Tests and security checks

| Check | How |
|---|---|
| Automated tests | `./mvnw test` |
| Secret scan | `gitleaks git -v` |
| Dependency scan | `./mvnw dependency-check:check` |
| Static analysis | `./mvnw compile spotbugs:spotbugs` |
| Dynamic scan | OWASP ZAP against http://localhost:8080 |
| Manual tests | See `docs/testing.md` |

Tests and the secret scan also run automatically on every push with GitHub Actions.

All results and evidence are in [`docs/testing.md`](docs/testing.md).

## Documentation

All design and security documents are in the `docs/` folder. AI assistance is declared in `AI_USAGE.md`.

## Limitations

- No HTTPS proxy yet; the app runs on localhost only.
- The ZAP scan did not log in, so pages behind login were tested manually.

## Licence

Academic coursework, not licensed for reuse. Third-party libraries are listed in `pom.xml`.
