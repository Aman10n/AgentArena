package com.agentarena.engine.adversarial;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AdversarialEngineTest {

    @Test
    void gameDetectsAWinningRowAndRejectsLaterMoves() {
        TicTacToeGame game = new TicTacToeGame();

        assertTrue(game.makeMove(0, 0));
        assertTrue(game.makeMove(1, 0));
        assertTrue(game.makeMove(0, 1));
        assertTrue(game.makeMove(1, 1));
        assertTrue(game.makeMove(0, 2));

        assertTrue(game.isGameOver());
        assertEquals(TicTacToeGame.PLAYER_X, game.getWinner());
        assertFalse(game.makeMove(2, 2));
        assertFalse(game.makeMove(-1, 0));
    }

    @Test
    void boardSnapshotCannotMutateTheGame() {
        TicTacToeGame game = new TicTacToeGame();
        game.makeMove(0, 0);

        int[][] snapshot = game.getBoard();
        snapshot[0][0] = TicTacToeGame.EMPTY;

        assertEquals(TicTacToeGame.PLAYER_X, game.getCell(0, 0));
    }

    @Test
    void minimaxBlocksAnImmediateHumanWin() {
        TicTacToeGame game = new TicTacToeGame();
        game.makeMove(0, 0); // X
        game.makeMove(1, 1); // O
        game.makeMove(0, 1); // X

        MinimaxAgent agent = new MinimaxAgent(9, true);

        assertArrayEquals(new int[]{0, 2}, agent.getBestMove(game));
        assertTrue(agent.getNodesEvaluated() > 0);
    }

    @Test
    void minimaxTakesAnImmediateWinningMove() {
        TicTacToeGame game = new TicTacToeGame();
        game.makeMove(0, 0); // X
        game.makeMove(1, 0); // O
        game.makeMove(2, 2); // X
        game.makeMove(1, 1); // O
        game.makeMove(0, 2); // X

        MinimaxAgent agent = new MinimaxAgent(9, true);

        assertArrayEquals(new int[]{1, 2}, agent.getBestMove(game));
    }
}
