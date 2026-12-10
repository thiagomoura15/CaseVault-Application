# Stride  Threat Model

    s = Spoofing - pretending to be someone else.

    t = Tampering - changing data you shouldn't, SQL injection.

    r = Repudiation - doing something then denying it.

    i = Information disclosure - seeing data you shouldn't.

    d = Denial of service - stopping the system from working for others.

    e = Elevation of privilege - accessing things your role isn't allowed.

## Risk scoring scale

Each threat is scored for likelihood and impact from 1 to 3. Risk = Likelihood × Impact.

| Score | Likelihood | Impact |
|---|---|---|
| 1 | Unlikely | Minor |
| 2 | Possible | Moderate |
| 3 | Likely | Severe |

### Risk Matrix

| Likelihood \ Impact | 1 Minor | 2 Moderate | 3 Severe |
|---|---|---|---|
| **3 Likely** | 3 Low | 6 Med | 9 High |
| **2 Possible** | 2 Low | 4 Med | 6 Med |
| **1 Unlikely** | 1 Low | 2 Low | 3 Low |

Risk bands: 1–3 Low, 4–6 Medium, 9 High.

## Data Flow Diagram for CaseVault

![CaseVault DFD](casevault-dfd.png)

# Thread Model:

List of threats found when applying STRIDE to each element of the data flow diagram with their risk score and response and control to each threat.

| Threat | DFD element | STRIDE | Likelihood | Impact | Risk | Response | Control | Req |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Stolen or guessed password is used to log in | Client user -> app | S | 3 | 3 | 9 High | Mitigate | Hashing, generic errors, account lockout| SR-01, SR-04 |
| Client sets orgId in a form to plant data in another tenant case | CaseVault app (tenant boundary) | T | 2 | 3 | 6 Med | Mitigate | DTOs | SR-10 |
| Analyst denies changing a case's status | Analyst -> app; Application logs | R | 2 | 2 | 4 Med | Mitigate | Audit with actor and time | SR-05 |
| Client reads another organisation's case by changing the ID | app -> Client user (tenant boundary) | I | 3 | 3 | 9 High | Mitigate | AccessPolicy | SR-02 |
| Stack trace reveals internals | app -> all users | I | 2 | 2 | 4 Med | Mitigate | Error handler | SR-11 |
| Huge uploads fill the disk | Evidence store | D | 2 | 2 | 4 Med | Mitigate | 10 MB limit | SR-03 |
| Client calls a case-manager action | CaseVault app (role boundary) | E | 2 | 3 | 6 Med | Mitigate | Role checks | SR-02 |
| Case manager misuses access to all cases | app -> Case manager | I | 1 | 3 | 3 Low | Accept | Audited case views | SR-05 |
| Storing clients personal contact details | PostgreSQL | I | 2 | 2 | 4 Med | Eliminate | Don't collect them (data minimisation) | – |
| Data edited directly in the database | PostgreSQL (data boundary) | T | 1 | 3 | 3 Low | Mitigate | Least-privilege DB user; database port not exposed | SR-05 |
| Audit entries altered or deleted to hide actions | Application logs | R | 2 | 3 | 6 Med | Mitigate | No delete endpoint; insert-only DB role (push goal) | SR-05 |
| Auditor sees evidence or notes | app -> Auditor | I | 2 | 3 | 6 Med | Mitigate | Role checks in AccessPolicy | SR-06 |
| Malicious or vulnerable dependency in the build | Developer / GitHub CI → app (supply chain) | T | 2 | 3 | 6 Med | Mitigate | Dependency-Check, pinned versions, Gitleaks | SR-12, SR-07 |
| Traffic read or changed in transit | User -><- app flows (internet boundary) | T, I | 2 | 3 | 6 Med | Partly mitigated (residual) | Secure cookie flag; HTTPS proxy (Caddy) planned, not yet built | SR-08 |
| Analyst opens a case not assigned to them | app -> Analyst (role boundary) | I | 2 | 2 | 4 Med | Mitigate | Assignment check in AccessPolicy | SR-02 |
| Script typed into a note or search box (XSS) | Client user → app | T | 2 | 3 | 6 Med | Mitigate | Validation, th:text escaping, CSP | SR-09 |
| SQL injection in the search term | app -><- PostgreSQL | T | 1 | 3 | 3 Low | Mitigate | JPA parameterised queries | SR-09 |
| HTML file renamed .pdf and uploaded | Client user -> app; Evidence store | T | 2 | 3 | 6 Med | Mitigate | Tika content check; download as attachment | SR-03 |
| Database password committed to Git | Developer / GitHub CI (supply chain) | I | 2 | 3 | 6 Med | Mitigate | Environment variables; Gitleaks | SR-07 |

### Reasoning:

Case manager misuses access to all cases, this was accepted as this role will need access to this feature on the CaseVault application , so it cannot be blocked or disabled. But with the Audit log, Auditors are able to spot this misuse and deal with it accordingly. 

Storing clients personal contact details, this is eliminate as this CaseVault does not need any users personal details to manage or address cases. so it doesnt collect them (data minimisation). Data that is never stored, cannot be stolen. 