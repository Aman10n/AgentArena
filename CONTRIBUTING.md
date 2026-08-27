# Contributing to Agent Arena

Thanks for improving Agent Arena. Focused fixes, algorithm additions, tests, accessibility improvements, and documentation updates are welcome.

## Development setup

1. Install JDK 17 and Maven 3.8 or newer.
2. Fork and clone the repository.
3. Create a short-lived branch from `main`.
4. Run `mvn clean verify` before opening a pull request.
5. Launch the application with `mvn exec:java` for manual UI validation.

MySQL is optional. Set `AGENT_ARENA_DB_ENABLED=false` when you do not need persistence.

## Pull requests

- Keep each pull request focused on one concern.
- Add or update tests for behavioral changes.
- Explain algorithmic trade-offs and complexity when introducing an algorithm.
- Preserve Swing thread safety: long-running work belongs outside the Event Dispatch Thread, while component updates belong on it.
- Do not commit `target/`, `out/`, `lib/`, `.class` files, credentials, or local IDE settings.

## Commit messages

Use a concise imperative subject, for example:

```text
Add bidirectional BFS visualizer
Fix unreachable multi-target result
Document offline database mode
```

## Reporting issues

Use the repository issue forms for reproducible bugs and feature proposals. Report vulnerabilities privately as described in [SECURITY.md](SECURITY.md).
