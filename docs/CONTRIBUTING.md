# Contributing

Use a feature branch for each coherent change, test it and ask the other member
to review the pull request. See [the team Git workflow](TEAM-GIT-WORKFLOW.md)
and [suggested responsibilities](TEAM-RESPONSIBILITIES.md).

Do not commit passwords, `.env`, build output, dependencies or real personal data.
Run `mvn test` in `backend/` and `npm run build` in `frontend/` when relevant.

When changing entities, update the schema, [system design](SYSTEM-DESIGN.md), demo
data and relevant tests. Update [API documentation](API-EN.md) and the incomplete
[OpenAPI specification](openapi.yaml) when API behavior changes. Keep the report,
slides and demo plan consistent with verified behavior.
