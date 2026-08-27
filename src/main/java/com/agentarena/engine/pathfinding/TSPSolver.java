package com.agentarena.engine.pathfinding;

import java.util.*;

public class TSPSolver {
    private List<int[]> fullPath = new ArrayList<>();
    private List<int[]> allExplored = new ArrayList<>();
    private int totalNodesExpanded = 0;
    private double totalCost = 0;

    /**
     * Solves multi-target pathfinding: visit all targets from the start node
     * using nearest-neighbor heuristic with A* for each segment.
     */
    public boolean solve(Grid grid, List<int[]> targets, String algo) {
        fullPath.clear();
        allExplored.clear();
        totalNodesExpanded = 0;
        totalCost = 0;

        if (targets.isEmpty()) return false;

        // Save original start/goal
        int origStartR = grid.getStartRow(), origStartC = grid.getStartCol();
        int origGoalR = grid.getGoalRow(), origGoalC = grid.getGoalCol();

        List<int[]> remaining = new ArrayList<>(targets);
        int cr = origStartR, cc = origStartC;
        boolean allTargetsReached = true;
        fullPath.add(new int[]{cr, cc});

        while (!remaining.isEmpty()) {
            // Find nearest unvisited target (Manhattan heuristic)
            int bestIdx = -1;
            double bestDist = Double.MAX_VALUE;
            for (int i = 0; i < remaining.size(); i++) {
                int[] t = remaining.get(i);
                double d = Math.abs(cr - t[0]) + Math.abs(cc - t[1]);
                if (d < bestDist) {
                    bestDist = d;
                    bestIdx = i;
                }
            }

            int[] next = remaining.remove(bestIdx);

            // Temporarily update grid start/goal
            grid.setStart(cr, cc);
            grid.setGoal(next[0], next[1]);
            grid.clearPath();

            boolean segmentFound = false;
            List<int[]> segment = null;

            if (algo.startsWith("BFS")) {
                BFS solver = new BFS();
                segmentFound = solver.solve(grid);
                segment = solver.getPath();
                if (segmentFound) {
                    allExplored.addAll(solver.getExplored());
                    totalNodesExpanded += solver.getNodesExpanded();
                    totalCost += segment.size() - 1;
                }
            } else if (algo.startsWith("DFS")) {
                DFS solver = new DFS();
                segmentFound = solver.solve(grid);
                segment = solver.getPath();
                if (segmentFound) {
                    allExplored.addAll(solver.getExplored());
                    totalNodesExpanded += solver.getNodesExpanded();
                    totalCost += segment.size() - 1;
                }
            } else if (algo.startsWith("Uniform")) {
                UniformCost solver = new UniformCost();
                segmentFound = solver.solve(grid);
                segment = solver.getPath();
                if (segmentFound) {
                    allExplored.addAll(solver.getExplored());
                    totalNodesExpanded += solver.getNodesExpanded();
                    totalCost += solver.getTotalCost();
                }
            } else {
                AStar solver = new AStar();
                segmentFound = solver.solve(grid);
                segment = solver.getPath();
                if (segmentFound) {
                    allExplored.addAll(solver.getExplored());
                    totalNodesExpanded += solver.getNodesExpanded();
                    totalCost += solver.getTotalCost();
                }
            }

            if (segmentFound && segment != null) {
                // Skip first node of segment (it's the current position, already in fullPath)
                for (int i = 1; i < segment.size(); i++) {
                    fullPath.add(segment.get(i));
                }
            } else {
                allTargetsReached = false;
                break;
            }

            cr = next[0];
            cc = next[1];
        }

        if (!allTargetsReached) {
            restoreGrid(grid, targets, origStartR, origStartC, origGoalR, origGoalC);
            return false;
        }

        // Final segment: route from the last target to the goal
        grid.setStart(cr, cc);
        grid.setGoal(origGoalR, origGoalC);
        grid.clearPath();

        boolean finalFound = false;
        List<int[]> finalSegment = null;

        if (algo.startsWith("BFS")) {
            BFS solver = new BFS();
            finalFound = solver.solve(grid);
            finalSegment = solver.getPath();
            if (finalFound) {
                allExplored.addAll(solver.getExplored());
                totalNodesExpanded += solver.getNodesExpanded();
                totalCost += finalSegment.size() - 1;
            }
        } else if (algo.startsWith("DFS")) {
            DFS solver = new DFS();
            finalFound = solver.solve(grid);
            finalSegment = solver.getPath();
            if (finalFound) {
                allExplored.addAll(solver.getExplored());
                totalNodesExpanded += solver.getNodesExpanded();
                totalCost += finalSegment.size() - 1;
            }
        } else if (algo.startsWith("Uniform")) {
            UniformCost solver = new UniformCost();
            finalFound = solver.solve(grid);
            finalSegment = solver.getPath();
            if (finalFound) {
                allExplored.addAll(solver.getExplored());
                totalNodesExpanded += solver.getNodesExpanded();
                totalCost += solver.getTotalCost();
            }
        } else {
            AStar solver = new AStar();
            finalFound = solver.solve(grid);
            finalSegment = solver.getPath();
            if (finalFound) {
                allExplored.addAll(solver.getExplored());
                totalNodesExpanded += solver.getNodesExpanded();
                totalCost += solver.getTotalCost();
            }
        }

        if (finalFound && finalSegment != null) {
            for (int i = 1; i < finalSegment.size(); i++) {
                fullPath.add(finalSegment.get(i));
            }
        }

        restoreGrid(grid, targets, origStartR, origStartC, origGoalR, origGoalC);

        return finalFound && fullPath.size() > 1;
    }

    private void restoreGrid(Grid grid, List<int[]> targets, int startRow, int startCol, int goalRow, int goalCol) {
        grid.setStart(startRow, startCol);
        grid.setGoal(goalRow, goalCol);
        for (int[] target : targets) {
            grid.setCell(target[0], target[1], Grid.CellType.MULTI_TARGET);
        }
    }

    public List<int[]> getFullPath() { return fullPath; }
    public List<int[]> getAllExplored() { return allExplored; }
    public int getTotalNodesExpanded() { return totalNodesExpanded; }
    public double getTotalCost() { return totalCost; }
}
