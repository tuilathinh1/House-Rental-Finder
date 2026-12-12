# Requirements status before deployment

This is a working checklist, not a claim of final compliance. Record evidence and
review the original assignment before submission.

## Verified locally on 12 December 2026

- The backend Java test suite passed using H2; this does not validate MySQL.
- The React frontend builds. Client utility tests cover duplicate-submit guarding,
  login rate-limit feedback and network failure messaging; they are not browser tests.
- The repository is public and includes an English report draft, schema and ERD.
- Three roles, BCrypt hashing, listing moderation and viewing conflict logic exist
  in the code. Verify them through the deployed application before the demo.

## Still to complete or verify

- Deploy with MySQL, confirm data persists and verify the public HTTPS URL.
- Prepare separate public test accounts for tenant, landlord and administrator.
- Review the [CRUD and filter matrix](CRUD-AND-FILTERS.md) and verify the four
  workflows on MySQL. Account deactivation and viewing cancellation preserve rows;
  confirm that these satisfy the rubric before treating them as DELETE.
- Confirm how the instructor counts many-to-many associative tables. The schema has
  a pure junction table `listing_amenities`; `favorites` and `reviews` connect
  accounts and listings and contain additional attributes.
- Validate realistic sample data and edge cases on the public database. The optional
  local demo seeder is disabled in the proposed public deployment.
- Test responsive layouts at desktop, tablet and mobile sizes and record screenshots.
- OpenAPI syntax and controller route coverage have been checked. Verify request,
  response and security behavior on MySQL and the deployed revision.
- Add deployment evidence, screenshots, actual contributions, AI-use details and
  individual reflections to the report; recheck page count and export a final PDF.
- Record real team contributions. The assignment requires 50 or more meaningful
  project commits and 20 or more significant commits per member; do not fabricate
  history, assign another person's identity or create empty commits.
- Rehearse the 10-minute presentation and demo plus 5 minutes of questions as stated
  in the submission announcement.

See [deployment preparation](RAILWAY-DEPLOYMENT.md), [system design](SYSTEM-DESIGN.md)
and [team workflow](TEAM-GIT-WORKFLOW.md).
