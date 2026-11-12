# Access Control Matrix
What each role can and cannot do in CaseVault. Every 'no' will be enforced server-side and each one will be checked through automated tests.

| Action | Client user | Analyst | Case manager | Auditor/admin |
| --- | --- | --- | --- | --- |
| Create case | Own org | No | Yes | No |
| View case | Own org | Assigned only | All | No |
| Set severity, category | On create | Assigned only | All | No |
| Change status, assign analyst | No | No | Yes | No |
| Add note or remediation | No | Assigned only | Yes | No |
| Upload evidence | Own org | Assigned only | Yes | No |
| Download evidence | Own org | Assigned only | Yes | No |
| Generate sanitised report | Own org (approved only) | Assigned only | Yes, and approve | No |
| View audit log | No | No | No | Yes |
| Disable account, revoke sessions | No | No | No | Yes |