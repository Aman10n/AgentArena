# Algorithm Notes

This document describes what the current implementations guarantee. Grid search uses four-directional movement with a unit cost per move.

## Search algorithms

| Algorithm | Frontier | Complete? | Optimal? | Typical complexity |
|---|---|---:|---:|---|
| Breadth-first search | FIFO queue | Yes, on a finite grid | Yes, for unit costs | `O(V + E)` time, `O(V)` space |
| Depth-first search | LIFO stack | Yes, on this finite visited grid | No | `O(V + E)` time, `O(V)` space |
| Uniform-cost search | Min-priority queue by path cost | Yes, for non-negative costs | Yes | `O((V + E) log V)` time, `O(V)` space |
| A* | Min-priority queue by `g + h` | Yes | Yes with the Manhattan heuristic used here | `O((V + E) log V)` bookkeeping; explored states depend on the heuristic |

`V` is the number of walkable cells and `E` is the set of legal neighbor transitions.

### Multi-target routing

`TSPSolver` is a TSP-style heuristic, not an exact Traveling Salesperson solver. It selects the nearest remaining target by Manhattan distance, uses the selected search algorithm for each route segment, and finally routes to the goal.

This is fast and visually useful, but it does not guarantee the globally shortest tour. A run succeeds only when every target and the final goal are reachable.

## Adversarial search

The tic-tac-toe agent uses depth-limited Minimax. Terminal positions score AI wins positively, human wins negatively, and draws neutrally. Faster wins and slower losses receive better scores.

| Variant | Worst-case time | Space | Note |
|---|---|---|---|
| Minimax | `O(b^d)` | `O(d)` recursion depth | Evaluates the game tree to the configured depth |
| Alpha-beta pruning | `O(b^d)` worst case; about `O(b^(d/2))` with ideal ordering | `O(d)` | Produces the same decision while pruning irrelevant branches |

`b` is the branching factor and `d` is the search depth.

## Constraint satisfaction

### Graph coloring

The solver assigns colors node by node and backtracks whenever an edge would connect equal colors. For `V` nodes and `k` colors, the worst case is `O(k^V)`.

### Cryptarithmetic

The solver assigns distinct digits to letters, prevents a multi-character word from starting with zero, and checks the resulting addition. With `L` distinct letters, the brute-force upper bound is `10! / (10 - L)!`; inputs with more than ten distinct letters are rejected.

The current implementation prioritizes clarity for learning. Column-wise carry propagation and constraint ordering would be natural performance improvements.
