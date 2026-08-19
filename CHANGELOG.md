# Changelog

This project uses layer-oriented commits so the implementation can be followed from persistence to user interface.

## Project History

- `c1be931` `feat: add backend` - initial application import.
- `4a6b5ac` `feat: add frontend` - React dashboard, authentication screens, payment views, and API clients.
- `c4a99a6` `chore: initial import - remaining files` - Docker Compose, environment template, and deployment documentation.
- `30c38a2` `chore: import backend into root repo` - root-level backend source, database schema, tests, and Docker build configuration.
- `66665ee` `chore(repo): clean generated artifacts and document workflow` - repository hygiene and contribution workflow.

## Future Commit Order

For new functionality, keep commits focused in this order when applicable:

1. `feat(db): ...` for schema changes.
2. `feat(api): ...` for backend contracts and behavior.
3. `test(api): ...` for backend coverage.
4. `feat(ui): ...` for frontend behavior.
5. `chore(infra): ...` for Docker and deployment changes.