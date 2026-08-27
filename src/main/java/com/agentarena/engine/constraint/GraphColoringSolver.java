package com.agentarena.engine.constraint;

import java.util.*;

public class GraphColoringSolver {
    private final int numNodes;
    private final List<int[]> edges;
    private final int numColors;
    private final int[] solution;  // color assignment for each node
    private int nodesEvaluated;

    public GraphColoringSolver(int numNodes, List<int[]> edges, int numColors) {
        if (numNodes <= 0) {
            throw new IllegalArgumentException("Graph must contain at least one node.");
        }
        if (numColors <= 0) {
            throw new IllegalArgumentException("At least one color is required.");
        }
        if (edges == null) {
            throw new IllegalArgumentException("Edges must not be null.");
        }

        this.numNodes = numNodes;
        this.edges = new ArrayList<>(edges.size());
        for (int[] edge : edges) {
            if (edge == null || edge.length < 2
                    || edge[0] < 0 || edge[0] >= numNodes
                    || edge[1] < 0 || edge[1] >= numNodes) {
                throw new IllegalArgumentException("Every edge must reference two valid node indices.");
            }
            this.edges.add(edge.clone());
        }
        this.numColors = numColors;
        this.solution = new int[numNodes];
        Arrays.fill(solution, -1);
        this.nodesEvaluated = 0;
    }

    public boolean solve() {
        nodesEvaluated = 0;
        Arrays.fill(solution, -1);
        return backtrack(0);
    }

    private boolean backtrack(int node) {
        if (node == numNodes) return true;
        nodesEvaluated++;

        for (int color = 0; color < numColors; color++) {
            if (isConsistent(node, color)) {
                solution[node] = color;
                if (backtrack(node + 1)) return true;
                solution[node] = -1;
            }
        }
        return false;
    }

    private boolean isConsistent(int node, int color) {
        for (int[] edge : edges) {
            if (edge[0] == node && edge[1] == node) return false;
            if (edge[0] == node && solution[edge[1]] == color) return false;
            if (edge[1] == node && solution[edge[0]] == color) return false;
        }
        return true;
    }

    public int[] getSolution() { return solution.clone(); }
    public int getNodesEvaluated() { return nodesEvaluated; }
}
