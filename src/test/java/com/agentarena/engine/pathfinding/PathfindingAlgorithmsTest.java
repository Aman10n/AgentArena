package com.agentarena.engine.pathfinding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PathfindingAlgorithmsTest {

    @Test
    void breadthFirstSearchFindsShortestPathOnOpenGrid() {
        Grid grid = new Grid(5, 5);
        BFS solver = new BFS();

        assertTrue(solver.solve(grid));
        assertEquals(4, solver.getPath().size() - 1);
        assertCoordinate(solver.getPath().get(0), 1, 1);
        assertCoordinate(solver.getPath().get(solver.getPath().size() - 1), 3, 3);
    }

    @Test
    void aStarAndUniformCostReturnTheOptimalCost() {
        Grid grid = new Grid(7, 7);
        grid.setWall(1, 2);
        grid.setWall(2, 2);
        grid.setWall(3, 2);
        grid.setWall(4, 2);

        AStar aStar = new AStar();
        UniformCost uniformCost = new UniformCost();

        assertTrue(aStar.solve(grid));
        assertTrue(uniformCost.solve(grid));
        assertEquals(uniformCost.getTotalCost(), aStar.getTotalCost());
        assertEquals(aStar.getPath().size() - 1, aStar.getTotalCost());
    }

    @Test
    void searchesReportFailureWhenTheStartIsIsolated() {
        Grid grid = new Grid(5, 5);
        grid.setWall(0, 1);
        grid.setWall(1, 0);
        grid.setWall(1, 2);
        grid.setWall(2, 1);

        assertFalse(new BFS().solve(grid));
        assertFalse(new DFS().solve(grid));
        assertFalse(new AStar().solve(grid));
        assertFalse(new UniformCost().solve(grid));
    }

    @Test
    void multiTargetSolverVisitsTargetAndRestoresGridEndpoints() {
        Grid grid = new Grid(7, 7);
        grid.addTarget(1, 4);
        List<int[]> targets = grid.getTargets();
        TSPSolver solver = new TSPSolver();

        assertTrue(solver.solve(grid, targets, "A* Search"));
        assertTrue(containsCoordinate(solver.getFullPath(), 1, 4));
        assertEquals(1, grid.getStartRow());
        assertEquals(1, grid.getStartCol());
        assertEquals(5, grid.getGoalRow());
        assertEquals(5, grid.getGoalCol());
        assertEquals(Grid.CellType.MULTI_TARGET, grid.getCell(1, 4));
    }

    @Test
    void multiTargetSolverFailsWhenAnyTargetIsUnreachable() {
        Grid grid = new Grid(7, 7);
        grid.setWall(2, 3);
        grid.setWall(3, 2);
        grid.setWall(3, 4);
        grid.setWall(4, 3);
        grid.addTarget(3, 3);

        TSPSolver solver = new TSPSolver();

        assertFalse(solver.solve(grid, grid.getTargets(), "BFS (Breadth-First)"));
        assertEquals(Grid.CellType.MULTI_TARGET, grid.getCell(3, 3));
    }

    private static boolean containsCoordinate(List<int[]> coordinates, int row, int col) {
        return coordinates.stream().anyMatch(point -> point[0] == row && point[1] == col);
    }

    private static void assertCoordinate(int[] coordinate, int row, int col) {
        assertEquals(row, coordinate[0]);
        assertEquals(col, coordinate[1]);
    }
}
