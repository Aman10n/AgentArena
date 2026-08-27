package com.agentarena.engine.pathfinding;

import java.util.*;

public class DFS {
    private int nodesExpanded = 0;
    private List<int[]> path = new ArrayList<>();
    private List<int[]> explored = new ArrayList<>();

    public boolean solve(Grid grid) {
        nodesExpanded = 0;
        path.clear();
        explored.clear();

        int sr = grid.getStartRow(), sc = grid.getStartCol();
        int gr = grid.getGoalRow(), gc = grid.getGoalCol();

        Deque<int[]> frontier = new ArrayDeque<>();
        Map<String, int[]> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        frontier.push(new int[]{sr, sc});
        visited.add(sr + "," + sc);

        while (!frontier.isEmpty()) {
            int[] curr = frontier.pop();
            int r = curr[0], c = curr[1];
            nodesExpanded++;
            explored.add(new int[]{r, c});

            if (r == gr && c == gc) {
                reconstructPath(parent, gr, gc, sr, sc);
                return true;
            }

            for (int[] n : grid.getNeighbors(r, c)) {
                String key = n[0] + "," + n[1];
                if (!visited.contains(key)) {
                    visited.add(key);
                    parent.put(key, new int[]{r, c});
                    frontier.push(n);
                }
            }
        }
        return false;
    }

    private void reconstructPath(Map<String, int[]> parent, int gr, int gc, int sr, int sc) {
        path.clear();
        int r = gr, c = gc;
        while (!(r == sr && c == sc)) {
            path.add(0, new int[]{r, c});
            int[] p = parent.get(r + "," + c);
            r = p[0];
            c = p[1];
        }
        path.add(0, new int[]{sr, sc});
    }

    public int getNodesExpanded() { return nodesExpanded; }
    public List<int[]> getPath() { return path; }
    public List<int[]> getExplored() { return explored; }
}
