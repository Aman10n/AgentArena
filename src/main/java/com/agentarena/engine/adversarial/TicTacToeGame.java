package com.agentarena.engine.adversarial;

public class TicTacToeGame {
    public static final int EMPTY = 0;
    public static final int PLAYER_X = 1;  // Human
    public static final int PLAYER_O = 2;  // AI

    private int[][] board;
    private int currentPlayer;
    private boolean gameOver;
    private int winner; // 0 = none/draw, 1 = X, 2 = O

    public TicTacToeGame() {
        reset();
    }

    public void reset() {
        board = new int[3][3];
        currentPlayer = PLAYER_X;
        gameOver = false;
        winner = 0;
    }

    public boolean makeMove(int row, int col) {
        if (row < 0 || row >= 3 || col < 0 || col >= 3 || gameOver || board[row][col] != EMPTY) {
            return false;
        }
        board[row][col] = currentPlayer;
        checkWinner();
        if (!gameOver) {
            currentPlayer = (currentPlayer == PLAYER_X) ? PLAYER_O : PLAYER_X;
        }
        return true;
    }

    private void checkWinner() {
        // Rows
        for (int i = 0; i < 3; i++) {
            if (board[i][0] != EMPTY && board[i][0] == board[i][1] && board[i][1] == board[i][2]) {
                winner = board[i][0];
                gameOver = true;
                return;
            }
        }
        // Columns
        for (int j = 0; j < 3; j++) {
            if (board[0][j] != EMPTY && board[0][j] == board[1][j] && board[1][j] == board[2][j]) {
                winner = board[0][j];
                gameOver = true;
                return;
            }
        }
        // Diagonals
        if (board[0][0] != EMPTY && board[0][0] == board[1][1] && board[1][1] == board[2][2]) {
            winner = board[0][0];
            gameOver = true;
            return;
        }
        if (board[0][2] != EMPTY && board[0][2] == board[1][1] && board[1][1] == board[2][0]) {
            winner = board[0][2];
            gameOver = true;
            return;
        }
        // Draw check
        boolean full = true;
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (board[i][j] == EMPTY) full = false;
        if (full) {
            gameOver = true;
            winner = 0;
        }
    }

    public int[][] getBoard() {
        int[][] copy = new int[3][3];
        for (int row = 0; row < 3; row++) {
            System.arraycopy(board[row], 0, copy[row], 0, 3);
        }
        return copy;
    }
    public int getCurrentPlayer() { return currentPlayer; }
    public boolean isGameOver() { return gameOver; }
    public int getWinner() { return winner; }

    public int getCell(int r, int c) { return board[r][c]; }

    // For Minimax: create a copy
    public TicTacToeGame copy() {
        TicTacToeGame g = new TicTacToeGame();
        for (int i = 0; i < 3; i++)
            System.arraycopy(board[i], 0, g.board[i], 0, 3);
        g.currentPlayer = this.currentPlayer;
        g.gameOver = this.gameOver;
        g.winner = this.winner;
        return g;
    }
}
