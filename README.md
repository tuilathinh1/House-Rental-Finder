# House Rental Finder

House Rental Finder is a course project for searching and managing rental listings.
Tenants can search, save listings and request viewings; landlords can publish listings
and respond to requests; administrators can moderate listings and manage accounts.
The application interface is in Vietnamese.

**Stack:** React and Vite; Spring Boot, Spring Security and Spring Data JPA; MySQL.
The older Thymeleaf interface remains in the backend for reference.

## Team

- Huỳnh Trịnh Phúc Thịnh - ITCSIU22230: backend and database, local MySQL
  verification, Railway configuration and selected public workflow checks.
- Nguyễn Tấn Hiếu - ITCSIU22045: individual contributions to be completed by
  the member.

## Public application

The application is deployed at
[House Rental Finder on Railway](https://worthy-empathy-production-0209024e.up.railway.app/).
The deployment uses a React frontend served by Nginx, a Spring Boot backend and a
MySQL service with a persistent volume. The public interface uses Vietnamese.

As observed on 12 December 2026, the public database contained 104 visible listings,
including 100 imported local demo listings. The imported descriptions identify the
properties as illustrative; they are not offers to rent. The Railway database is
separate from the local MySQL database.

Public test accounts were prepared for the tenant, landlord and administrator
roles. Provide the current test credentials to the instructor in the submission
comment; do not commit production or personal passwords to the repository. Public
demo listings are owned by `owner2@example.com`; the original listing created during
manual testing belongs to `owner@test.com`.

## Repository layout

| Path | Purpose |
| --- | --- |
| `frontend/` | React application |
| `backend/` | Spring Boot application and Java tests |
| `database/` | MySQL schema, update scripts and ERD |
| `docs/` | API notes, technical guides and diagrams |
| `submission/` | Technical report (Word and PDF) |
| `scripts/` | Development helper scripts |
| `.github/workflows/` | GitHub Actions build and tests |

## Prerequisites

- JDK 17 or later and Maven 3.6.3 or later.
- Node.js 24 and npm.
- MySQL 8 and an account with permission to create or update tables.
- Internet access for first-time dependency installation and address services.

## Run locally with MySQL on Windows

Create an empty database using MySQL Workbench or another MySQL client:

```sql
CREATE DATABASE IF NOT EXISTS house_rental_finder
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

From the repository root, start the backend in PowerShell:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\chay-backend-mysql.ps1 -Demo
```

Enter your MySQL username and password when prompted. The password is not displayed.
The demo profile creates sample data if the demo accounts do not already exist.
Back up any existing database before starting an updated application; Hibernate
currently uses `ddl-auto=update`.

Open a second PowerShell window at the repository root:

```powershell
cd frontend
npm ci
npm run dev
```

Open the Vite address, normally `http://localhost:5173`. Keep both terminals open.
Stop each process with Ctrl+C. Localhost is not a public submission URL.

## Demo accounts

Development-only credentials for a fresh database with the `demo` profile and
without a `DEMO_PASSWORD` override:

| Role | Email | Password |
| --- | --- | --- |
| Tenant | `demo-tenant@example.com` | `demo1234` |
| Landlord | `demo-owner@example.com` | `demo1234` |
| Administrator | `demo-admin@example.com` | `demo1234` |

Existing accounts are not reset. Do not reuse these shared credentials on a public
deployment; prepare separate test accounts for the instructor.

## Temporary H2 run

H2 is an in-memory alternative for a quick local check, not a substitute for testing
MySQL. From the repository root:

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=h2,demo"
```

Run the React frontend in another terminal as above. H2 data is lost when the backend
stops. Address dropdowns and street suggestions require external services.

## Verification

Observed on 12 December 2026 for the checked revision and environments:

- The backend Maven test suite passed 108 tests using H2; this is not equivalent
  to a full MySQL or production test.
- The React frontend utility suite passed 4 tests. These do not replace automated
  end-to-end browser tests.
- On Railway, registration and login, listing creation, photo upload, administrator
  approval, public search, viewing requests and landlord confirmation were
  exercised manually. A confirmed viewing, listing and image remained visible
  after backend and frontend redeployment.
- A later read-only public check returned 104 listings, 51 apartment listings and
  HTTP 200 for a listing image. These counts are a snapshot and can change.

The tests below can be repeated locally:

```powershell
cd backend
mvn test
node --test src/test/js/*.test.cjs
```

Java tests use H2. The Node tests exercise legacy Thymeleaf browser scripts, not
automated React UI tests. From a separate terminal:

```powershell
cd frontend
npm ci
npm test
npm run build
```

### Check how passwords are stored

`SecurityConfig` configures Spring Security's `BCryptPasswordEncoder`.
`AccountService` hashes passwords when creating or changing an account, and the
`accounts.password_hash` column stores the resulting hash. To inspect only a
masked prefix in a local MySQL database, run this read-only query in Workbench:

```sql
SELECT id, email,
       CONCAT(LEFT(password_hash, 7), '...') AS hash_prefix,
       CHAR_LENGTH(password_hash) AS hash_length
FROM house_rental_finder.accounts
ORDER BY id
LIMIT 10;
```

A standard BCrypt hash is 60 characters and commonly starts with `$2a$`, `$2b$`
or `$2y$`. The prefix and length are a format check, not proof that a password is
correct: Spring Security verifies the candidate password against the stored hash
when a user signs in. Keep hashes and real passwords out of screenshots and public
repositories. This query checks the local database; Railway has a separate database.

See [API overview](docs/API-EN.md), [system design](docs/SYSTEM-DESIGN.md),
[MySQL schema](database/schema.sql), [deployment notes](docs/DEPLOYMENT.md) and
[Railway deployment preparation](docs/RAILWAY-DEPLOYMENT.md).

## Current limitations

- The public deployment has been checked for selected workflows, but complete
  CRUD, authorization, responsive, load, backup and restore coverage remains open.
- A backend redeployment was followed by frontend upstream timeouts; redeploying
  the frontend restored access. A permanent reconnection fix still needs testing
  and deployment.
- Confirm how the instructor counts 100+ records in main tables: the public
  database has more than 100 listings, but fewer accounts and viewing requests.
- Existing listings without structured location fields may require owners to
  select a province and ward again. Location suggestions use external services.
- Viewing confirmation is not a rental contract, and the app has no distinct
  rented status; owners can archive a listing through the existing workflow.

Do not commit `.env`, real credentials, personal data or generated build directories.

## Submission documents

- [English technical report (Word, submission review)](submission/report/House-Rental-Finder-Technical-Report-Submission-Review.docx)
- [English technical report (PDF, submission review)](submission/report/House-Rental-Finder-Technical-Report-Submission-Review.pdf)
- [English API overview](docs/API-EN.md)
- [Final testing and submission guide](docs/FINAL-TEST-GUIDE.md)
- [Railway deployment preparation](docs/RAILWAY-DEPLOYMENT.md)

The report is a review copy: complete and confirm the members' individual
contributions and reflections, review the AI-use account, and verify the rubric
before submission.
See the [requirements checklist](docs/REQUIREMENTS-STATUS.md), [team responsibilities](docs/TEAM-RESPONSIBILITIES.md) and [Git workflow](docs/TEAM-GIT-WORKFLOW.md).
