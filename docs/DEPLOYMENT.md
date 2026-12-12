# Deployment notes

The repository includes Dockerfiles and Docker Compose. A public deployment and
a successful Docker run have not been verified for this version. Localhost does
not satisfy the requirement for an externally accessible application.

## Local Docker trial

1. Start Docker Desktop.
2. Copy `.env.example` to `.env` at the repository root and set distinct secrets.
3. Run `docker compose up --build` from the repository root.
4. Open `http://localhost:8088` for the React frontend.
5. Stop with Ctrl+C and `docker compose down`. Do not add `-v` if the MySQL
   volume must be retained.

## Public deployment checklist

For a concrete candidate setup, see [Railway deployment preparation](RAILWAY-DEPLOYMENT.md).

- Select a host, configure persistent MySQL storage and supply secrets through
  environment settings.
- Publish the frontend over HTTPS and route API, login, logout and photo requests
  to the backend. Compose binds ports to localhost; a reverse proxy or a different
  hosting configuration is required.
- Do not enable shared demo credentials publicly. Bootstrap an administrator with
  `APP_ADMIN_EMAIL` and `APP_ADMIN_PASSWORD`, then create test accounts.
- Verify the public URL and each role from another network. Test search, uploads,
  moderation and viewing conflicts on MySQL. Record actual results in the report.
- Arrange database backups and test restoration. `ddl-auto=update` is not a
  versioned migration system.
