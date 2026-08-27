# Architecture

Agent Arena is a modular Java Swing desktop application. The UI owns interaction and animation, engine packages own algorithm state, and the database layer is an optional adapter for run metrics.

```mermaid
flowchart TB
    User["User"] --> UI["Swing UI"]
    UI --> Search["Pathfinding engines"]
    UI --> Game["Adversarial engine"]
    UI --> CSP["Constraint solvers"]
    Search --> Metrics["Run metrics"]
    Game --> Metrics
    CSP --> Metrics
    Metrics --> DB["Optional MySQL adapter"]
```

## Packages

| Package | Responsibility |
|---|---|
| `com.agentarena.ui` | Windows, panels, controls, animation, visual theme, and analytics table |
| `com.agentarena.engine.pathfinding` | Grid model, BFS, DFS, uniform-cost search, A*, and multi-target routing |
| `com.agentarena.engine.adversarial` | Tic-tac-toe state and Minimax with optional alpha-beta pruning |
| `com.agentarena.engine.constraint` | Graph coloring and cryptarithmetic backtracking solvers |
| `com.agentarena.db` | Optional database initialization, persistence, and aggregate queries |

## Runtime flow

1. `Main` installs FlatLaf and creates `MainFrame` on Swing's Event Dispatch Thread.
2. `MainFrame` creates each feature panel and routes navigation through a `CardLayout`.
3. Expensive pathfinding and Minimax work runs through `SwingWorker` so the interface remains responsive.
4. Panels animate or render results on the Event Dispatch Thread.
5. Completed runs are passed to `DatabaseManager`; if MySQL is disabled or unavailable, the application remains usable in offline mode.

## Design boundaries

- Engine classes do not depend on Swing and can be tested independently.
- The UI may read engine results but should not implement search logic.
- Database failure must never prevent a simulation from running.
- Credentials enter through environment variables or Java system properties, never source control.
- Generated artifacts are produced by Maven and are not versioned.

## Extension points

To add a new algorithm:

1. implement it in the appropriate engine package;
2. expose deterministic metrics and result accessors;
3. add unit tests for success, failure, and edge cases;
4. connect it to a panel without moving algorithm logic into the UI;
5. document its guarantees and complexity in `docs/ALGORITHMS.md`.
