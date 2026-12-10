# Incident Runbook

This file will explain what to do if a security incident happens in CaseVault.

## Where to look

- Audit log: log in as auditor1 and open /admin/audit
- App logs: docker compose logs app
- Container status: docker compose ps

## Suspected compromised account

1. Log in as auditor1 and open /admin/users.
2. Click Disable on the account. This also logs the user out straight away.
3. Check the audit log to see what the account did.

## Repeated failed logins

1. The account locks for 15 minutes after 5 failed attempts.
2. Check the audit log for LOGIN_FAILED and ACCOUNT_LOCKED events.
3. If it keeps happening, disable the account.

## Leaked password or secret

1. Change the password in .env and in GitHub Secrets.
2. Restart with docker compose down then docker compose up -d.
3. Run gitleaks git -v to check for other leaks.

## Vulnerable dependency

1. Upgrade the library version in pom.xml.
2. Run the tests and the dependency scan again.
3. Add it to the findings register in docs/testing.md.

## App not working after an update

1. Check docker compose logs app for the error.
2. Roll back with git checkout v1.0.0 then docker compose up -d --build.

## After any incident

Write down what happened and what was done, and add it to the findings register.
