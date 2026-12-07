# Automated Tests

|ID   |Test file |Test name  |What its checking   |
|---|---|---|---|
|AT-01   |LoginSecurityTest   |unknownVisitorIsSentToLogin   |Trying to visit /cases without logging in, takes them to /login instead   |
|AT-02   |LoginSecurityTest   |wrongPasswordIsRejected   |Wrong password is rejected with a generic error |
|AT-03   |CaseAccessTest   |clientCannotViewOtherOrgCase   |LDX client openng a Knox case gets a 404   |
|AT-04    |CaseAccessTest   |clientCanViewOwnOrgCase   |Knox client opening a Knox case gets a 200|
|AT-05    |CaseAccessTest   |unassignedAnalystCannotViewCase   |Unassigned anaalyst gets a 404    |
|AT-06    |CaseAccessTest  |clientCannotAssignAnalyst   |Client psoting to /assign gets a 403|
|AT-07    |NoteAndStatusTest   |clientCannotAddNote   |Client posting a note gets a 403   |
|AT-08    |NoteAndStatusTest   |noteTextIsEscaped   |<script> in a note comes back escaped   |
|AT-09    |NoteAndStatusTest    |invalidStatusJumpIsRejected   |OPEN to Closed gets 400   |
|AT-10    |FileUploadTest   |validTextFileIsAccepted   |A real .txt uploaded is accepted    |
|AT-11    |FileUploadTest   |disguisedFileIsRejected   |Text renamed to .pdf gets 400|
|AT-12    |FileUploadTest  |disallowedExtensionIsRejected   |A .exe upload gets 400   |
|AT-13    |FileUploadTest  |otherOrgCannotDownloadEvidence  |LDX downloading a Knox file gets 404   |
|AT-14          |SearchReportAdminTest   |searchStaysInsideOwnOrganisation   |LDX search never shows knox cases   |
|AT-15          |SearchReportAdminTest   |sqlInjectionInSearchFindsNothingExtra   |' OR 1=1 -- returns nothing extra   |
|AT-16          |SearchReportAdminTest  |auditorCannotViewReport   |Auditor opening a case report gets 404|
|AT-17          |SearchReportAdminTest  |auditorCanViewAuditLog   |Auditor opens /admin/audit returns 200   |
|AT-18          |SearchReportAdminTest   |clientCannotViewAuditLog   |Client opening /admin/adudit gets 403   |
|AT-19          |SearchReportAdminTest   |clientCannotDisableAccount   |Client posting /admin/users/{id}/disable gets 403   |
|AT-20        |BindingAndAuditTest   |extraOrgIdFieldIsIgnored   |Extra orgId in new case form is ignored   |
|AT-21        |BindingAndAuditTest   |caseViewIsAudited   |Opening a case writes a CASE_VIEWED row   |
