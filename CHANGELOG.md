# Changelog

Notable changes to Agent Arena are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and version numbers follow semantic versioning.

## [Unreleased]

### Added

- Cross-platform Maven build and CI checks on Linux and Windows.
- Automated tests for search, adversarial, and constraint-solving engines.
- Contribution, security, issue, and pull-request guidance.

### Changed

- Database settings now come from environment variables or Java system properties.
- Multi-target search now reports failure when any required target is unreachable.
- Build scripts now use the reproducible Maven workflow.

### Security

- Removed hard-coded and guessed database passwords.

## [1.0.0] - 2026-08-27

### Added

- Interactive BFS, DFS, uniform-cost, and A* pathfinding visualizations.
- Multi-target nearest-neighbor routing.
- Tic-tac-toe Minimax agent with optional alpha-beta pruning.
- Graph-coloring and cryptarithmetic constraint solvers.
- Optional MySQL-backed simulation analytics.
