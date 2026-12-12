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
- Nguyễn Tấn Hiếu - ITCSIU22045: frontend usability and tests (confirmation,
  success and retry messages, small-screen fixes, 18 frontend tests), local
  XAMPP (MariaDB) setup and Windows troubleshooting notes, and screenshots.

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
| `docs/` | OpenAPI specification, validation dependencies, diagrams and screenshots |
| `submission/` | Technical report (Word and PDF) |
| `scripts/` | Development helper scripts |
| `.github/workflows/` | GitHub Actions build and tests |

## Prerequisites

- JDK 17 or later and Maven 3.6.3 or later.
- Node.js 24 and npm.
- MySQL 8 and an account with permission to create or update tables. XAMPP's
  MariaDB also works locally with one extra setting; see
  [Using XAMPP (MariaDB)](#using-xampp-mariadb).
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

### Using XAMPP (MariaDB)

XAMPP includes MariaDB rather than MySQL 8. The application targets MySQL 8, but it
runs locally on XAMPP's MariaDB 10.11 with one extra setting.

1. Open the XAMPP Control Panel and start **MySQL**. The default `root` account
   has no password.
2. Create the database with the SQL statement above, using MySQL Workbench or
   phpMyAdmin.
3. In the PowerShell window that will run the backend, set the Hibernate dialect
   before starting the script:

```powershell
$env:SPRING_JPA_DATABASE_PLATFORM = "org.hibernate.dialect.MariaDBDialect"
powershell -ExecutionPolicy Bypass -File .\scripts\chay-backend-mysql.ps1 -Demo
```

Press Enter at both prompts to use `root` with an empty password.

Without this setting, Hibernate assumes MySQL 8 and locks rows with
`SELECT ... FOR UPDATE OF ...`. MariaDB rejects the `OF` clause (error 1064), so
actions that lock a listing, such as saving a favorite, managing photos or editing
a listing, fail with HTTP 500. The variable applies only to the current window;
set it again whenever you open a new one.

## Environment variables and deployment

The backend reads `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` for MySQL. Set
`APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD` for the bootstrap administrator and
`PORT` for the service. Configure secrets in the hosting platform; do not commit
them. Bootstrap credentials do not reset an existing account. See
[.env.example](.env.example) for local container settings.

On Railway, the MySQL template uses a persistent volume; the backend uses the
`/backend` root and the frontend uses `/frontend`. Configure backend MySQL
variables with Railway service references. The frontend requires `PORT` and
`BACKEND_UPSTREAM`, pointing to the backend's private domain and port 8080.
Publish the frontend domain and keep the database private. The exact Railway
reference syntax uses the service name configured in that project.

To try the local Docker setup, start Docker Desktop, copy `.env.example` to
`.env`, set the required values, run `docker compose up --build` from the root,
and open `http://localhost:8088`. Stop with Ctrl+C and `docker compose down`;
avoid `-v` if retaining the database volume. The Docker workflow has not been
verified in the reported public checks. Back up the database separately and
verify restoration; a volume is not a backup.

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

## Troubleshooting on Windows

- **Use PowerShell, not Command Prompt.** Commands in this README use PowerShell
  syntax such as `$HOME` and `$env:`. In Command Prompt, `cd $HOME\Desktop` fails
  with "The system cannot find the path specified." A PowerShell prompt starts with
  `PS`; type `powershell` to switch, or set Windows PowerShell as the default
  profile in Windows Terminal settings.
- **The first backend start is slow.** Maven downloads dependencies before the
  application starts. Wait for a line containing `Started HouseRentalApplication`
  before opening the frontend.
- **Use a third window for other commands.** The backend and the Vite dev server
  each keep their window busy. Run `git`, `npm test` and `npm run build` in another
  PowerShell window.
- **HTTP 500 when saving favorites or managing listings with XAMPP.** The backend
  is running against MariaDB without the dialect setting. See
  [Using XAMPP (MariaDB)](#using-xampp-mariadb).

## Verification

Observed on 12 December 2026 for the checked revision and environments:

- The backend Maven test suite passed 108 tests using H2; this is not equivalent
  to a full MySQL or production test.
- The React frontend utility suite passed 18 tests covering duplicate-submit
  guarding, the API client (CSRF, error and response handling) and display
  formatting, and `npm run build` succeeded. These do not replace automated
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

To validate the OpenAPI document and compare controller mappings, run from the
repository root (Python 3.10 or later):

```powershell
py -3 -m pip install -r docs/requirements.txt
py -3 scripts/validate_openapi.py
```

This checks the specification and mapping coverage, not every runtime response
or authorization rule.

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

## Architecture and database

React sends same-origin requests through Vite locally or Nginx in the deployed
frontend. Spring Security checks sessions, roles and CSRF; controllers call
services and Spring Data JPA repositories, which access MySQL. H2 is used for
tests and local demos.

![Application architecture](docs/diagrams/Architecture-React-Spring-MySQL.png)

The [MySQL schema](database/schema.sql) and ER diagrams describe the database:
[listings, photos and amenities](docs/diagrams/ERD-en-01-tin-va-tien-nghi.png),
[accounts, favorites and reviews](docs/diagrams/ERD-en-02-yeu-thich-va-danh-gia.png),
[viewings, notifications and audit](docs/diagrams/ERD-en-03-lich-va-thong-bao.png),
and the [editable diagram](docs/diagrams/ERD-English.drawio).

## API

The [OpenAPI specification](docs/openapi.yaml) documents the endpoints, roles
and request formats. The React client uses a session and CSRF protection:
obtain a token from `GET /api/v1/csrf` before a state-changing request and
obtain a fresh token after login or logout. Login uses `POST /login` with form
fields `username` and `password`. Server-side checks enforce roles and ownership.

Main endpoint groups include `/api/v1/listing-cards` for public search,
`/api/v1/listings` and `/api/v1/my-listings` for listings,
`/api/v1/favorites`, `/api/v1/viewings`, `/api/v1/notifications`, and
`/api/v1/admin` for administration. Refer to OpenAPI for exact methods and paths.

## Screenshots

- [Home on mobile](docs/screenshots/home-mobile.png)
- [Home on tablet](docs/screenshots/home-tablet.png)
- [Listing search results](docs/screenshots/listing-results.png)
- [Administrator dashboard on mobile](docs/screenshots/admin-dashboard-mobile.png)
- [Landlord listings](docs/screenshots/landlord-listings.png)
- [Saved listing confirmation on mobile](docs/screenshots/listing-saved-mobile.png)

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

The report is a review copy: complete and confirm the members' individual
contributions and reflections, review the AI-use account, and verify the rubric
before submission.
