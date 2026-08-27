<p align="center">
  <img src="docs/assets/agent-arena-banner.svg" alt="Agent Arena — Interactive AI Algorithm Laboratory" width="100%">
</p>

<p align="center">
  <a href="https://github.com/Aman10n/AgentArena/actions/workflows/ci.yml"><img src="https://github.com/Aman10n/AgentArena/actions/workflows/ci.yml/badge.svg" alt="CI status"></a>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" alt="Java 17">
  <img src="https://img.shields.io/badge/UI-Java%20Swing-6C63FF" alt="Java Swing">
  <img src="https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven&logoColor=white" alt="Maven build">
</p>

Agent Arena is an interactive Java desktop laboratory for exploring classical AI algorithms. It combines animated pathfinding, adversarial search, constraint solving, and optional MySQL analytics in one dark-themed Swing application.

## Highlights

| Environment | What you can explore |
|---|---|
| Pathfinding Engine | Draw obstacles, move endpoints, animate BFS, DFS, uniform-cost search, and A* |
| Multi-Target Routing | Visit several targets with a nearest-neighbor TSP-style heuristic and a selected segment solver |
| Adversarial Arena | Play tic-tac-toe against depth-limited Minimax with optional alpha-beta pruning |
| Constraint Chamber | Auto-color a graph and solve word-addition cryptarithmetic puzzles with backtracking |
| Agent Analytics | Compare outcomes, nodes evaluated, path cost, and runtime when MySQL persistence is enabled |

The engine packages do not depend on Swing, which keeps the algorithms independently testable and easier to extend.

## Algorithm guarantees

| Algorithm | Complete | Optimal in this grid | Core strategy |
|---|---:|---:|---|
| BFS | Yes | Yes | FIFO frontier |
| DFS | Yes | No | LIFO frontier |
| Uniform-cost search | Yes | Yes | Lowest accumulated cost first |
| A* | Yes | Yes | Path cost plus Manhattan heuristic |
| Minimax | To configured depth | Decision-optimal at searched depth | Alternating max/min game tree |
| Alpha-beta | Same as Minimax | Same as Minimax | Prunes branches that cannot change the decision |

The multi-target mode is intentionally heuristic; it is not an exact Traveling Salesperson solver and does not promise a globally shortest tour. See [Algorithm Notes](docs/ALGORITHMS.md) for complexity and implementation details.

## Quick start

### Requirements

- JDK 17 or newer
- Maven 3.8 or newer
- MySQL 8.x only if you want persistent analytics

### Run from Maven

```bash
git clone https://github.com/Aman10n/AgentArena.git
cd AgentArena
mvn clean verify
mvn exec:java
```

MySQL is optional. To start explicitly in offline mode:

```bash
AGENT_ARENA_DB_ENABLED=false mvn exec:java
```

On Windows, you can use either included launcher after installing Java and Maven:

```powershell
.\build_and_run.ps1
```

```bat
build_and_run.bat
```

### Build a runnable JAR

```bash
mvn clean package
java -jar target/agent-arena.jar
```

## Optional database configuration

If a configured MySQL connection fails, Agent Arena continues in offline mode; simulations still work but analytics are not persisted.

| Environment variable | Java property | Default |
|---|---|---|
| `AGENT_ARENA_DB_ENABLED` | `agentarena.db.enabled` | `true` |
| `AGENT_ARENA_DB_URL` | `agentarena.db.url` | `jdbc:mysql://localhost:3306/` |
| `AGENT_ARENA_DB_NAME` | `agentarena.db.name` | `agent_arena` |
| `AGENT_ARENA_DB_USER` | `agentarena.db.user` | `root` |
| `AGENT_ARENA_DB_PASSWORD` | `agentarena.db.password` | empty |

Use [.env.example](.env.example) as a reference, then export the values through your shell or IDE. The application does not automatically read a `.env` file. Never commit real credentials.

Example with Java system properties:

```bash
java \
  -Dagentarena.db.user=agent_arena_app \
  -Dagentarena.db.password=your-local-password \
  -jar target/agent-arena.jar
```

The configured MySQL account needs permission to create the selected database on first launch and to create, read, and write the `simulation_runs` table.

## Project design

```mermaid
flowchart LR
    UI["Swing interface"] --> Engines["Algorithm engines"]
    Engines --> Results["Paths · moves · solutions"]
    Results --> UI
    Results --> DB["Optional MySQL analytics"]
```

| Location | Purpose |
|---|---|
| `src/main/java/com/agentarena/engine` | Search, adversarial, and constraint algorithms |
| `src/main/java/com/agentarena/ui` | Swing panels, animation, controls, and theme |
| `src/main/java/com/agentarena/db` | Optional MySQL persistence adapter |
| `src/test/java` | Automated engine tests |
| `docs` | Architecture and algorithm notes |
| `.github` | CI, dependency updates, and contribution templates |

Read the full [Architecture Guide](docs/ARCHITECTURE.md) before adding a new engine or UI environment.

## Quality checks

```bash
mvn clean verify
```

The test suite covers successful and unreachable paths, optimal grid cost, endpoint restoration, Minimax blocking and winning moves, defensive game state, graph coloring, and cryptarithmetic validation. GitHub Actions runs the build on Linux and Windows with Java 17.

## Contributing and security

Contributions are welcome through focused pull requests. Start with [CONTRIBUTING.md](CONTRIBUTING.md), and review [SECURITY.md](SECURITY.md) before reporting a vulnerability or handling database configuration.

## Author

Built and maintained by [Aman Koley](https://github.com/Aman10n).

If Agent Arena helps you understand an algorithm, consider starring the repository and sharing what you would like to visualize next.
