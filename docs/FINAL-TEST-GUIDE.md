# Final testing and submission guide

Use disposable local data first. Record the date, Git commit, environment,
expected result, actual result and pass/fail for each test. Never mark a test as
passed without running it. The public deployment is a separate environment.

## 1. Start a local H2 demo

Open PowerShell at the project root. H2 is temporary and its data disappears when
the backend stops. The address suggestions may require internet access.

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=h2,demo"
```

Keep that terminal open. In a second PowerShell window at the project root:

```powershell
cd frontend
npm ci
npm run dev
```

Open the Vite URL printed in the second terminal, normally `http://localhost:5173`.
For a fresh H2 demo without a `DEMO_PASSWORD` override, the local-only accounts
are `demo-tenant@example.com`, `demo-owner@example.com` and
`demo-admin@example.com`, each with password `demo1234`. Do not use these shared
credentials on a public deployment.

## 2. Run automated checks

In a new terminal at the project root:

```powershell
cd backend
mvn test
node --test src/test/js/*.test.cjs
```

In another terminal at the project root:

```powershell
cd frontend
npm ci
npm test
npm run build
```

The Java tests use H2. The backend JavaScript tests exercise legacy Thymeleaf
scripts; the frontend utility tests do not replace full browser testing. For the
optional OpenAPI check, install Python 3.10 or newer and run at the project root:

```powershell
py -3 -m pip install -r docs/requirements.txt
py -3 scripts/validate_openapi.py
```

The OpenAPI check validates the document and compares API controller mappings;
it does not validate every response payload or authorization rule at runtime.

## 3. Walk through the application

| Test | Steps | Expected result |
| --- | --- | --- |
| Guest search | Search by province, ward and a price range | Only matching visible listings appear |
| Guest detail | Open a visible listing | Details, amenities and available images load |
| Validation | Enter invalid rent or mismatched passwords | A useful error appears; data is not saved |
| Registration | Register a fresh tenant account | The account is created with tenant permissions |
| Tenant login | Sign in as the tenant | Tenant navigation and profile are available |
| Favorites | Save and remove an available listing | The saved list reflects each action |
| Viewing | Send one future viewing request | A success message appears and the form resets |
| Duplicate | Try the same active request at the same time | The server rejects the duplicate |
| Landlord create | Sign in as landlord and create a listing with an image | The listing is pending and not publicly visible |
| Moderation | Sign in as admin and approve the pending listing | The listing becomes visible in public search |
| Landlord update | Edit an owned listing, then archive it | Changes are saved; archived listing is not public |
| Access control | Try admin functions using a tenant account | The server denies access |
| Booking conflict | For one landlord, confirm a viewing; attempt another within one hour | The conflicting appointment is rejected by the server |
| Review | Try reviewing without an eligible confirmed viewing | The form shows an error near the review input |
| Notification | Mark a notification read and unread | The displayed state changes |
| Logout | Sign out and revisit a protected page | Authentication is required again |

For a conflict test, use distinct tenants and future times, and ensure the same
landlord owns both listings. The system may reject a conflicting request when it
is submitted or when it is confirmed, depending on existing confirmed bookings.

## 4. Responsive and MySQL checks

In the browser developer tools, inspect 1920 x 1080, 768 x 1024 and 375 x 667.
Check navigation, search, forms, readable text and horizontal overflow on the main
screens; screenshots of the home page alone do not prove all screens are responsive.

For MySQL use a separate test database, not a database containing valuable data.
Follow the root README and perform the role, moderation, search and viewing tests
again. Compare the actual schema and constraints to `database/schema.sql`, then
restart the service to confirm data persists. H2 results do not establish MySQL
compatibility. Back up any database before changing an existing schema.

## 5. Before submission

- Deploy the tested revision; verify the HTTPS URL from another network.
- Create separate test accounts for each role and share their credentials only in
  the submission comment as requested by the instructor.
- Update the English report with actual screenshots, deployment results, team
  contributions, AI-use details and each member's own reflection. Recheck the
  required 25-30 pages excluding appendices; export a final PDF.
- Verify the public GitHub link, README, ERD and report/slide versions. Count
  genuine contributions and compare them with the course requirements.
- Submit the report PDF and slide file. Paste GitHub URL, public app URL and role
  accounts in the comment. Do not submit a source ZIP.
- Rehearse the 10-minute presentation and demo plus 5 minutes of questions.
  Screenshots or a recorded demo may be used as a backup; the assignment calls
  for a live demo, and the provided submission announcement does not require a video.
