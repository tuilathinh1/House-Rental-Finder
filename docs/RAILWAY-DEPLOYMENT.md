# Railway deployment preparation

This is an untested deployment plan, not a record of a successful deployment.
Railway is a candidate because it supports separate services, private networking
and a MySQL template. Plan limits and availability can change. Verify the current
[Railway free-plan terms](https://docs.railway.com/pricing/free-plan) before use.
The owner must create or sign in to a Railway account and authorize repository access.

## Before starting

- Push the intended revision to GitHub and verify that the repository is accessible.
- Do not use the local database or personal credentials. Prepare a dedicated
  administrator password of 12-72 UTF-8 bytes and keep it outside Git.
- Plan a backup and confirm that the chosen plan provides persistent database storage.
- The default public deployment below does not enable the demo profile. Create
  separate accounts and listings for testing after deployment.

## Services

Create an empty Railway project and add services named exactly `MySQL`, `Backend`
and `Frontend`. Railway supports [root directories for isolated monorepos](https://docs.railway.com/deployments/monorepo).
Connect both application services to the same repository:

| Service | Source | Root directory | Port |
| --- | --- | --- | --- |
| MySQL | Railway MySQL template | Not applicable | Template-provided |
| Backend | GitHub repository | `/backend` | Set `PORT=8080`; Spring currently listens on 8080 |
| Frontend | GitHub repository | `/frontend` | Set `PORT=8080`; Nginx template listens on `PORT` |

Configure the service root directories before the first build. Railway detects
each service's Dockerfile in its source root. See the [MySQL variables](https://docs.railway.com/databases/mysql).

## Backend variables

In the `Backend` service, configure:

```text
PORT=8080
DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}
DB_USERNAME=${{MySQL.MYSQLUSER}}
DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}
APP_ADMIN_EMAIL=<dedicated-admin-email>
APP_ADMIN_PASSWORD=<unique-strong-password>
```

Enter the last two values in Railway's variable settings. Do not put real values
in this file or commit them. Do not set `SPRING_PROFILES_ACTIVE=demo` on a public
deployment. The admin bootstrap creates an account only if the email is not
already present; changing the environment variable does not reset an existing account.

## Frontend variables and public domain

In the `Frontend` service, configure:

```text
PORT=8080
BACKEND_UPSTREAM=http://${{Backend.RAILWAY_PRIVATE_DOMAIN}}:8080
```

The frontend Nginx template routes API, login, logout and photo requests to the
backend. Generate a public domain for the **Frontend** in Settings → Networking →
Public Networking. Keep the database private. See [Railway networking](https://docs.railway.com/networking).

## Verify and prepare submission

1. Deploy the services and inspect build and startup logs for errors.
2. Open the frontend's HTTPS URL from a different network.
3. Sign in as the bootstrap administrator; register a tenant and a landlord with
   dedicated test credentials, then create and approve a listing.
4. Check search, photo upload, viewing requests, the one-hour conflict rule and role
   restrictions. Restart and verify that MySQL data persists.
5. Record the actual URL, test credentials, results and service configuration in
   the report and submission comment. Keep passwords out of Git.

The hosting plan, these settings and the application have not yet been validated
together. If the rubric requires larger seed data, prepare it safely for the
deployment; do not assume an empty database satisfies that requirement.
