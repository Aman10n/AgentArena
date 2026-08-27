package com.agentarena.engine.constraint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ConstraintSolversTest {

    private static final List<int[]> TRIANGLE = List.of(
        new int[]{0, 1},
        new int[]{1, 2},
        new int[]{2, 0}
    );

    @Test
    void graphColoringFindsAValidThreeColorAssignment() {
        GraphColoringSolver solver = new GraphColoringSolver(3, TRIANGLE, 3);

        assertTrue(solver.solve());
        int[] colors = solver.getSolution();
        assertNotEquals(colors[0], colors[1]);
        assertNotEquals(colors[1], colors[2]);
        assertNotEquals(colors[2], colors[0]);
    }

    @Test
    void graphColoringRejectsTriangleWithOnlyTwoColors() {
        assertFalse(new GraphColoringSolver(3, TRIANGLE, 2).solve());
    }

    @Test
    void graphColoringRejectsASelfLoop() {
        assertFalse(new GraphColoringSolver(1, List.of(new int[]{0, 0}), 3).solve());
    }

    @Test
    void cryptarithmeticSolverProducesAConsistentMapping() {
        CryptarithmeticSolver solver = new CryptarithmeticSolver("A", "B", "C");

        assertTrue(solver.solve());
        Map<Character, Integer> solution = solver.getSolution();
        assertEquals(solution.get('C').intValue(), solution.get('A') + solution.get('B'));
        assertNotEquals(solution.get('A'), solution.get('B'));
        assertNotEquals(solution.get('A'), solution.get('C'));
        assertNotEquals(solution.get('B'), solution.get('C'));
    }

    @Test
    void cryptarithmeticSolverRejectsNonAlphabeticInput() {
        assertFalse(new CryptarithmeticSolver("SEND!", "MORE", "MONEY").solve());
    }
}
