# Contributing

## Development Flow

Keep changes small and organized by the layer they affect:

1. Database: schema changes in `backend/Db/`.
2. Backend: Spring Boot API, security, services, repositories, and tests in `backend/`.
3. Frontend: React pages, components, services, and styles in `frontend/`.
4. Infrastructure: Docker, environment templates, and deployment documentation at the repository root.

Run the relevant checks before committing:

```powershell
cd backend
./mvnw.cmd test

cd ..\frontend
npm ci
npm run build
```

## Commit Convention

Use Conventional Commits with a clear scope:

```text
<type>(<scope>): <short imperative description>
```

Examples:

- `feat(db): add payment settlement tables`
- `feat(api): expose refund endpoints`
- `fix(auth): reject expired JWTs`
- `feat(ui): add transaction history view`
- `chore(infra): update compose health checks`

Keep generated output, local environment files, IDE settings, and secrets out of commits. Pull requests should explain the behavior changed and include the validation commands that were run.

## Existing History

The initial import is preserved in these milestones:

- Database schema and Spring Boot backend
- React frontend
- Root Docker and environment configuration

Future changes should continue this layer-oriented history rather than combining unrelated database, API, UI, and infrastructure changes in one commit.