package com.agentarena.engine.pathfinding;

import java.util.*;

public class UniformCost {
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

        // Priority queue: [row, col, cost]
        PriorityQueue<double[]> frontier = new PriorityQueue<>(Comparator.comparingDouble(a -> a[2]));
        Map<String, double[]> parent = new HashMap<>();
        Map<String, Double> costSoFar = new HashMap<>();

        frontier.add(new double[]{sr, sc, 0});
        costSoFar.put(sr + "," + sc, 0.0);

        while (!frontier.isEmpty()) {
            double[] curr = frontier.poll();
            int r = (int) curr[0], c = (int) curr[1];
            double cost = curr[2];
            String key = r + "," + c;

            if (cost > costSoFar.getOrDefault(key, Double.MAX_VALUE)) continue;

            nodesExpanded++;
            explored.add(new int[]{r, c});

            if (r == gr && c == gc) {
                totalCost = cost;
                reconstructPath(parent, gr, gc, sr, sc);
                return true;
            }

            for (int[] n : grid.getNeighbors(r, c)) {
                double newCost = cost + 1.0;
                String nKey = n[0] + "," + n[1];
                if (newCost < costSoFar.getOrDefault(nKey, Double.MAX_VALUE)) {
                    costSoFar.put(nKey, newCost);
                    parent.put(nKey, new double[]{r, c});
                    frontier.add(new double[]{n[0], n[1], newCost});
                }
            }
        }
        return false;
    }

    private void reconstructPath(Map<String, double[]> parent, int gr, int gc, int sr, int sc) {
        path.clear();
        int r = gr, c = gc;
        while (!(r == sr && c == sc)) {
            path.add(0, new int[]{r, c});
            double[] p = parent.get(r + "," + c);
            r = (int) p[0];
            c = (int) p[1];
        }
        path.add(0, new int[]{sr, sc});
    }

    public int getNodesExpanded() { return nodesExpanded; }
    public double getTotalCost() { return totalCost; }
    public List<int[]> getPath() { return path; }
    public List<int[]> getExplored() { return explored; }
}
