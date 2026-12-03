# Misuse cases:
These are some external and internal misuse cases for CaseVault. Which describes ways attackers or insiders can try to misuse CaseVault, controls that stop each one and the expected system response.

|ID   |Misuser does   |Threatens   |Control   |Expected Result   |
|---|---|---|---|---|
|MC-01   |Client changes the case ID in the URL to another case that is owned by an organisation they are not in.  |O1   |Before running the case, the access policy will compare the cases organisation with the user that is logged in.   |404 so it will look like the case doesnt exist so attacker will learn nothing. CASE_ACCESS_DENIED audited in the log.  |
|MC-02   |Analyst opens a case not assigned to them.  |O1  |Staff can only open cases that are assigned to the, check for every request.   |404 so again it doesnt look like the case exists so attackers learn nothing. Audited so that multiple attemps shows on the log.   |
|MC-03   |Client adds orgId or status fields to a form.   |O1|Form binds to DTO (Data Transfer Object) classes holding only the fields that a user is allowed to set. So the server will fill in orgId and status itself.   |Spring will drop any extra fiedls and ownership cannot change. |
|MC-04   |Client calls a case-manager action directly.   |O1   |Server side role check, Each endpoint checks the users role before it runs.   |403 forbidden as the action isnt a secret it just is allowed by that user, the attemped is logged.   |
|MC-05   |Script tag typed into a note or search box.  |O4   |Validation check to ensure input is sensible, th:text makes sure whatever the user typed is shown as plain text, content security policy (CSP) which blocks inline scripts.   |The script tag should appear but only as plain text and not run.   |
|MC-06   |SQL injection in the search term.   |O1   |JPA parameterised queries, so the search term is sent as a parameter and sperate from the SQL so it cannot change the query (prevent SQL Injections).   |Inputs like 1=1 is searched for as plain text and never as instructions to the database.   |
|MC-07   |HTML file renamed .pdf and uploaded .  |O4   |Apache tika will read the files actual bytes and not the name to find true file type, content disposition attackment used as back up, so if file did get past tika then it will save the file to downloads instead of running in web page.     |Upload is refused because the real type is not PDF and the attempt is logged.   |
|MC-08   |Database password committed to Git.   |O5   |Secrets are only read from environment variables at runtime, so no passwords in code. Gitleaks scans every commit in CI.  |No secrets in the repository and if one did slip in the build will fail.   |
|MC-09   |Library with a known critical CVE.   |O2,O5   |OWASP Dependancy-Check, so each library gets check against the public database of known library vulnerabilities.   |the report names the vulnerable libraries and then can upgrade them. Save report as evidence.   |
|MC-10        |Insider tries to delete audit rows.   |O2   |Application has no way to edit or delete audit log entries and admin actions are logged aswell.   |not possible through the application as not endpoint for audit entries, so tampering in the database is a seperate risk that is covered by database hardening. |
|MC-11        |Forced error to read a stack trace.   |O5   |Errors do not show full details just refernce ID as full details only go to server log.    |The user will only see the reference ID, which matches to log entry.   |
|MC-12        |Automated password guessing and username probing.   |O1   |Wrong username or password will give the same message, BCrypt makes each password check slow.   |Attacker wont be able to tell if the username exists and each guest will take time.   |
|MC-13        |Case manager browses every clients cases without need.   |O1   |All case views will be written in the audit log with who and when.   |Their jobs need this access so it cant be blocked but as it is being logged, auditors can spot the misuse.   |
|MC-14   |Attacker keeps using a stolen login after the account has been disabled.   |O1   |Disabling an account will end all its active sessions and blocks new logins.   |The attacker's next request is sent to the login page and they cannot log back in. The account disable is audited.   |
|MC-15        |Auditor tries to open case, report or evidence file by typing address.                                                                            |O1     |AccessPolicy gives auditors no case access, only can access audit log and user list                                                                               |404, so the auditor will learn nothing about the case                                                                                                                     |

## Detailed Misuse Cases:
### MC-01: Cross tenant case access
Misuser - a logged in client user from organisation A who wants to harm or wants to find out about other clients organisations.

Scenario - while viewing their case in /cases/40, the user notices they can change the case number in the url and changes it to /cases/43, which belongs to organisation B. They keep trying other numbers to see what they can access.

System response - Before returning any case to the user, AccessPolicy checks if the case belongs to the logged in users organisation. So because the current user is not with organisation B, the request will the be rejected with a 404 Not found error and not 403 forbidden so tat attackers dont know if there is actual a case or not. all of these attempts will be recorded on the audit log as Case_Access_Denied with the user, the case ID and the time, so repeated probing is visible to the auditors. 

Links - Threaten O1, Controlled by SR-02, verified by the test clientCannotViewOtherOrgCase.

### MC-13: Case manager browsing without need

Misuser - A case manager at Northbridge, a trusted insider with their role allowing them to view every clients cases. 

Scenario - Out of curiosity, malicious intent or personal gain, the case manager opens and reads cases that they have no reason to look at which include well known client incidents. 

System response - the system cant block this as viewing the cases is apart of the role job. instead of blocking this feature, all case views will be recorded in the audit log with who viewed which case and when. Auditors can then review the logs and spot the misuse of somoone opening to many cases that there not supposed there not managing. 

Links - Threaten O1, controlled by SR-05, verified by the test caseViewIsAudited.
