# House Rental Finder

House Rental Finder is a course project for searching and managing rental listings.
Tenants can search, save listings and request viewings; landlords can publish listings
and respond to requests; administrators can moderate listings and manage accounts.
The application interface is in Vietnamese.

**Stack:** React and Vite; Spring Boot, Spring Security and Spring Data JPA; MySQL.
The older Thymeleaf interface remains in the backend for reference.

## Repository layout

| Path | Purpose |
| --- | --- |
| `frontend/` | React application |
| `backend/` | Spring Boot application and Java tests |
| `database/` | MySQL schema, update scripts and ERD |
| `docs/` | Technical report, API notes and diagrams |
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

See [API overview](docs/API-EN.md), [system design](docs/SYSTEM-DESIGN.md),
[MySQL schema](database/schema.sql), [deployment notes](docs/DEPLOYMENT.md) and
[Railway deployment preparation](docs/RAILWAY-DEPLOYMENT.md).

## Current limitations

MySQL and Docker still require end-to-end verification in the team's environment.
A public application URL has not been verified. API behavior and the schema need further verification against the assignment and
the target MySQL environment. Old listings require owners to select a province and ward again.
Do not commit `.env`, real credentials, personal data or generated build directories.

## Submission documents

- [English technical report (editable Word)](docs/House-Rental-Finder-Technical-Report-EN.docx)
- [English technical report (draft PDF)](docs/House-Rental-Finder-Technical-Report-DRAFT.pdf)
- [English API overview](docs/API-EN.md)
- [Final testing and submission guide](docs/FINAL-TEST-GUIDE.md)
- [Railway deployment preparation](docs/RAILWAY-DEPLOYMENT.md)

The report is a draft: complete the deployment evidence, public URL, role accounts,
individual contributions and reflections, and verify the rubric before submission.
See the [requirements checklist](docs/REQUIREMENTS-STATUS.md), [team responsibilities](docs/TEAM-RESPONSIBILITIES.md), [Git workflow](docs/TEAM-GIT-WORKFLOW.md) and the [presentation plan](docs/PRESENTATION-PLAN.md).
