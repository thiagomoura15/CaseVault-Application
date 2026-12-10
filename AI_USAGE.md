# AI Usage Declaration

This file declares how AI assistance was used in CaseVault, as required by the CYS22301 assessment brief. I remain responsible for every submitted component: I reviewed, ran and tested all AI-assisted work, and I can explain each part.

**Tool used:** Claude (Anthropic) used as a tutor, reviewer and coding assistant.

## How AI was used

| Area | What AI helped with | What I did |
|---|---|---|
| Planning | Breaking the project into phases and explaining secure-design concepts (sessions, CSRF, access control, OWASP Top 10) | Chose the scenario, scope and requirements; made the final design decisions recorded in `docs/adr/` |
| Application code | Explained Spring Security, JPA and Thymeleaf concepts, provided example code for features and helped guide and explain code throughout process and helped debug errors  | Integrated and adapted the code to my design, added comments explaining each part, ran and debugged it, and verified it with the automated and manual tests |
| Security fixes | Suggested fixes for scanner findings: Content-Security-Policy directives (F-10), `Locale.ROOT` (F-05), `List.copyOf` (F-06), and converting HTML comments to Thymeleaf parser comments (F-11) | Applied or approved each fix, re-ran the scans and confirmed the findings were closed |
| Testing | Structuring the test plan in docs/testing.md, and explaining how to perform manual tests | Performed every manual test myself (MT-01 to MT-41), took all screenshots and recorded the real results |
| Scan triage | Explaining how to read Dependency-Check, SpotBugs and ZAP reports, and the CWE/OWASP taxonomy | Ran every scan myself and made the final triage decision for each finding (F-01 to F-13) |
| CI pipeline | Drafted .github/workflows/ci.yml | Set up GitHub Secrets, pushed and confirmed the pipeline passes (TS-06) |
| Docker | Wrote Dockerfile, .dockerignore and docker-compose.yml and explained each hardening setting. Then guided me step by step through rebuilding the setup in a separate practice copy of the project | Built and ran the containers and verified each control with tests MT-36 to MT-41. To understand how it is created, I rebuilt it myself in a separate copy: generated a starting point with docker init, fixed the generated Dockerfile when it failed to build with Spring Boot 4, added the database and then added and tested each hardening setting one at a time. The submitted files are the original tested versions |
| README| Drafted README.md from the project files, including run instructions, seeded users, test and scan commands and limitations.| Checked every command and instruction against my project and corrected anything inaccurate |
## What AI was not used for

- AI did not run any tests or scans; all results in docs/testing.md come from my own runs.
- No test results, findings or evidence were invented.
- No real client data or secrets were shared with the AI tool.

## How AI output was verified

- All code was compiled and covered by the automated tests (21 passing) and CI.
- Security-relevant changes were re-tested with the scan or manual test that found the issue.
- Explanations were cross-checked against official documentation (Spring, OWASP, Docker, GitHub Docs).
