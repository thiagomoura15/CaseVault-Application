# CaseVault

Northbridge Cyber Response is a fictional consultancy that helps small and medium-sized organisations respond to security incidents.

Northbridge's analysts currently share their investigation notes, evidence files and remediation reports by email and through shared folders. Once files are sent over email, this immediately puts Northbridge and the organisations that they work with at risk because they can be forwarded to the wrong person, kept after the case is closed and there is no record of who opened or edited these files. And because all of the clients evidence sits in the same inboxes and folders, mistakes can easily happen and expose one client's incidents to another client. 

This is where CaseVault comes in. It is a web application where each user only sees the cases their organisation and role allow, evidence is stored in a secure and controlled way and security relevant actions are recorded in an audit log.   

## Functional Requirements:
The following requirements are taken from the brief:
* **FR-01** Must authenticate securely and terminate sessions.
* **FR-02** Can create and view cases.
* **FR-03** Assign a case category, severity, status and owner.
* **FR-04** Add investigation notes and remediation actions.
* **FR-05** Upload and retrieve authorised, non-malicious evidence files.
* **FR-06** Search or filter cases without exposing unauthorised records.
* **FR-07** Generate a sanitised case summary or remediation report.
* **FR-08** Record security-relevant events in a protected audit log.
* **FR-09** Provide an administrator function for disabling accounts or revoking access.

## Roles:

* **Client User** - clients from different organisations will be able to create incidents, upload authorised evidence and will only be able to view their own organisation’s cases. 
* **Security analyst** - Northbridge analysts will be able to only investigate cases that are assigned to them, record findings and add remediation actions. 
* **Case manager** - Northbridge case managers will be able to assign analysts, view all cases and change case status. Approving reports before clients see them as push goal. 
* **Auditor/Administrator** - Northbridge Administrator will be able to review security events, account activity in the audit log, check system health and disable accounts without automatically having access to all the evidence content.

## Scope:
In scope: the nine functional requirements above for four roles, deployed locally in Docker using synthetic data only.

Out of scope: real client data, live malware, MFA, email notifications, mobile apps.

## Assumptions:
- One Northbridge deployment will serve several client organisations.
- Client users belong to their own organisation; analysts, case managers and auditors are Northbridge staff.
- Staff are trusted but their actions are monitored through the audit log.

## Asset register:

What CaseVault needs to protect, how sensitive each asset is and what part of theCIA triad matter most for each asset. 

Key property uses the CIA triad: C = confidentiality, I = integrity, A = availability.
| Asset | Classification | Key property | Why it matters |
| --- | --- | --- | --- |
| Evidence files | Restricted | C, I| Contains client private incident data. If leaked, the client can be harmed and if altered then the investigation can no longer be trusted. |
| Case notes and findings         | Restricted         | C     | Eplains how a client was attacked and where they are weak, which an attack would want to know.                                                                                   |
| Case details (title, category, serverity, status, owner) | Confidential         | C, I     | Knowing a client had an incident is still sensitive. a wrong serverity or status will mean the case is mishandled.                                                                                    |
| Remediation report                                  | Confidential         | I     | Clients will follow this, so it needs to be correct. Manager approval before the client sees it as push goal.                                                                                    |
| Password hashes                                                    | Restricted         | C     | If attackers steal this then they can crack them on their on computers and login as a user.                                                                                  |
| Session IDs                                                    | Restricted         | C     | Whoever has a valid session ID will be logged in as that user without needing the password.                                                                                    |
| Secrets (database password)                                                    | Restricted         | C     | The database password can unlock all of CaseVault's data at once.                                                                                    |
| Audit log | Internal | I, A | To prove who did what and when, if anyone can change or delete it, it proves nothing.|
| Source code and dependencies          | Internal        | I    | if an attacker changes the code or library in use, they can switch off every other security control.                                                                                    |

## Users and Trust Levels:

Each user and their trust level in the application, with what they can and cannot do:

|User   |Trust  |Allowed   |Not allowed   |
|---|---|---|---|
|Client user   |Low (External) |create incidents, upload authorised evidence,view their own organisation’s cases and their reports.  |See other organisation cases, read analyst notes, change status or case assignement, see audit log.   |
|Security analyst   |Medium (Staff)   |Work on assigned cases: view, add notes and remediation, upload.   |Open cases not assigned to them, approve reports, manage accounts.  |
|Case manager   |High (Staff)   |See all cases, assign analysts, change status.  |Edit or delete audit records, disable accounts, alter evidence files.    |
|Auditor/Administrator   |Nigh (Seperate job)   |Read audit logs, disable accounts.   |Read evidence or notes, edit the audit log.   |
|Anonymous visitor   |None   |See login page.   |Access anything else.   |
|Attacker with stolen login   |Gained Victim's Rights  |Whatever the victims role allows them to do.   |Keep access after the account is disabled.    |

## Security objectives:

These objectives describe the security goals CaseVault will meet. Each one links to the assets it protects and the security areas used to achieve it.

|ID   |Objective   |Main Asset  |Security Area  |
|---|---|---|---|
|O1   |Case records and evidence are only readable by the client's own organisation and the staff assign to them.   |Evidence, notes, report, case details   |Authentication (login, sessions) - role and tenant aware authorsation check on every request.  |
|O2   |Every security-relevant action is attribultable to an indivdiual and connot be altered.   |Audit log   |Security logging of key actions (who, what, where) protected audit log with no edit or delete.  |
|O3  |Auditors can review acitivty without reading any evidence content.   |Evidence, Audit log   |Authorisation with Seperation of jobs, so no roles have access to all features.|
|O4   |Uploaded files and user input cant run in another users browser.   |Evidence, notes   |File upload checks (real type, size, download as attachment), input validation and output coding against XSS, so that only shows up as plain text and never run as code.  |
|O5   |Secrets, credentials and internal details never appear in code, logs or error messages.   |Secrets, password hashes, session IDs   |Passwords and keys kept in environment variables, never in code or Git, error pages show only a reference ID and not internal details, libraries scanned for known vulnerabilities.  |

## Security requirements:

Turns each objective into specific, testable requirements that each link to an OWASP ASVS chapter (industry standard checklist for what secure web application should do) and how each one will be verified.

|ID   |Requirement   |OWASP ASVS 5.0 chapter |Verified by   |
|---|---|---|---|
|SR-01   |Password only stored as BCrypt or Argon2id hashes.   |V6 Authentication  |Code review and databse check.   |
|SR-02   |Every case, note, file and report loook up checks organisation and case assignment server side.    |V8 Authorisation   |Access tests    |
|SR-03   |Uploads - PDF,PNG,JPG,TXT only, max 10 MB, type checked, random stored names.   |V5 File Handling   |Upload tests   |
|SR-04|Account lockout after 5 failures.   |V6 Authentication   |Test    |
|SR-05   |Security events are audited without secrets and cannot be edited or deleted through app.|V16 Security Logging and Error Handling   |Tests, Code review   |
|SR-06   |Auditors cannot access evidence or notes.   |V8 Authorisation   |Test   |
|SR-07   |No secrets in source code oe Git history.  |V13 Configuration   |Gitleaks   |
|SR-08   |Sessions have 15 minute idle timeout, HttpOnly so no javascript can be read, secure only through https, same site cookie to help stop Cross Site Request Forgery (CSRF), new id at login , logging out closes session on server and the browser.    |V7 Session Management   |Tests, manual check   |
|SR-09   |Server side input validation, output encoding and CSRF tokens on every form.   |V1 Encoding and Sanitisation, V2 Validation   |Tests, ZAP (tools that scan and produce report)   |
|SR-10   |Owner and status fields are set by the server and never bound from forms.   |V8 Authorisation  |Test (MC-03)   |
|SR-11   |Errors show a generic message and reference ID only   |V16 Security Logging and Error Handling   |Test, ZAP   |
|SR-12   |No dependency with a known critical vulnerability   |V15 Secure Coding and Architecture   |Dependency-Check   |
|SR-13   |Disabling an account immediately will end all of its active sessions and blocks new logins.|V7 Session Management   |Test   |

## Traceability table:

Links each objective to the misuse case that threaten it, the requirement then prevents this. Then the test will prove it.

| Objective | Misuse case | Requirement | Test / evidence (planned) |
| --- | --- | --- | --- |
| O1 | MC-01| SR-02 | clientCannotViewOtherOrgCase (expects 404) |
| O1 | MC-02 | SR-02 | unassignedAnalystCannotViewCase (expects 404) |
| O1 | MC-03  | SR-10 | extraOrgIdFieldIsIgnored |
| O1 | MC-04  | SR-02 | clientCannotAssignAnalyst (expects 403) |
| O4 | MC-05  | SR-09 | noteTextIsEscaped, ZAP scan |
| O1 | MC-06  | SR-09 | sqlInjectionInSearchFindsNothingExtra|
| O4 | MC-07 | SR-03 | disguisedFileIsRejected|
| O5 | MC-08 | SR-07 | Gitleaks report in CI |
| O2, O5 | MC-09 | SR-12 | Dependency-Check report in CI |
| O2 | MC-10 | SR-05 | Code review (no edit or delete endpoint for audit events), manual check of the audit log page |
| O5 | MC-11  | SR-11 | Manual check of the error page, ZAP scan |
| O1 | MC-12 | SR-01, SR-04 | wrongPasswordIsRejected, database check of hashes |
| O1 | MC-13 | SR-05 | caseViewIsAudited (residual risk accepted) |
| O1 | MC-14 | SR-13 | manual two-browser test |
| O1   | MC-15     | SR-06      | auditorCannotViewReport (expects 404)                        |