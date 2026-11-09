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
* **Case manager** - Northbridge case managers will be able to assign analysts, view all cases, change case status and approve reports. 
* **Auditor/Administrator** - Northbridge Administrator will be able to review security events, account activity in the audit log, check system health and disable accounts without automatically having access to all the evidence content.

## Scope
In scope: the nine functional requirements above for four roles, deployed locally in Docker using synthetic data only.

Out of scope: real client data, live malware, MFA, email notifications, mobile apps.

## Assumptions
- One Northbridge deployment serving several client organisations.
- Client users belong to their own organisation; analysts, case managers and auditors are Northbridge staff.
- Staff are trusted but their actions are monitored (audit log).
