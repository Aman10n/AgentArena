package com.agentarena.engine.pathfinding;

import java.util.*;

public class AStar {
    private int nodesExpanded = 0;
    private double totalCost = 0;
    private List<int[]> path = new ArrayList<>();
    private List<int[]> explored = new ArrayList<>();

    public boolean solve(Grid grid) {
        nodesExpanded = 0;
        totalCost = 0;
        path.clear();
        explored.clear();

        int sr = grid.getStartRow(), sc = grid.getStartCol();
        int gr = grid.getGoalRow(), gc = grid.getGoalCol();

        // PQ: [row, col, g-cost, f-cost]
        PriorityQueue<double[]> frontier = new PriorityQueue<>(Comparator.comparingDouble(a -> a[3]));
        Map<String, int[]> parent = new HashMap<>();
        Map<String, Double> gCost = new HashMap<>();

        double h = manhattan(sr, sc, gr, gc);
        frontier.add(new double[]{sr, sc, 0, h});
        gCost.put(sr + "," + sc, 0.0);

        while (!frontier.isEmpty()) {
            double[] curr = frontier.poll();
            int r = (int) curr[0], c = (int) curr[1];
            double g = curr[2];
            String key = r + "," + c;

            if (g > gCost.getOrDefault(key, Double.MAX_VALUE)) continue;

            nodesExpanded++;
            explored.add(new int[]{r, c});

            if (r == gr && c == gc) {
                totalCost = g;
                reconstructPath(parent, gr, gc, sr, sc);
                return true;
            }

            for (int[] n : grid.getNeighbors(r, c)) {
                double newG = g + 1.0;
                String nKey = n[0] + "," + n[1];
                if (newG < gCost.getOrDefault(nKey, Double.MAX_VALUE)) {
                    gCost.put(nKey, newG);
                    double f = newG + manhattan(n[0], n[1], gr, gc);
                    parent.put(nKey, new int[]{r, c});
                    frontier.add(new double[]{n[0], n[1], newG, f});
                }
            }
        }
        return false;
    }

    private double manhattan(int r1, int c1, int r2, int c2) {
        return Math.abs(r1 - r2) + Math.abs(c1 - c2);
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
    public double getTotalCost() { return totalCost; }
    public List<int[]> getPath() { return path; }
    public List<int[]> getExplored() { return explored; }
}
