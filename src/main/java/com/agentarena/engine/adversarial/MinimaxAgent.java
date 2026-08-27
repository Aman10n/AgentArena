package com.agentarena.engine.adversarial;

import java.util.ArrayList;
import java.util.List;

public class MinimaxAgent {
    private int maxDepth;
    private boolean useAlphaBeta;
    private int nodesEvaluated;
    private List<String> thoughtLog;

    public MinimaxAgent(int maxDepth, boolean useAlphaBeta) {
        setMaxDepth(maxDepth);
        this.useAlphaBeta = useAlphaBeta;
        this.thoughtLog = new ArrayList<>();
    }

    public void setMaxDepth(int maxDepth) {
        if (maxDepth < 1 || maxDepth > 9) {
            throw new IllegalArgumentException("Search depth must be between 1 and 9.");
        }
        this.maxDepth = maxDepth;
    }
    public void setUseAlphaBeta(boolean useAlphaBeta) { this.useAlphaBeta = useAlphaBeta; }
    public int getNodesEvaluated() { return nodesEvaluated; }
    public List<String> getThoughtLog() { return List.copyOf(thoughtLog); }

    public int[] getBestMove(TicTacToeGame game) {
        if (game == null) {
            throw new IllegalArgumentException("Game must not be null.");
        }
        if (game.isGameOver()) {
            return new int[]{-1, -1};
        }
        if (game.getCurrentPlayer() != TicTacToeGame.PLAYER_O) {
            throw new IllegalStateException("MinimaxAgent can only move on the AI turn.");
        }

        nodesEvaluated = 0;
        thoughtLog.clear();
        thoughtLog.add("═══ AI Turn ═══");
        thoughtLog.add("Algorithm: " + (useAlphaBeta ? "Minimax + Alpha-Beta Pruning" : "Standard Minimax"));
        thoughtLog.add("Search Depth: " + maxDepth);
        thoughtLog.add("───────────────");

        int bestScore = Integer.MIN_VALUE;
        int bestRow = -1, bestCol = -1;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (game.getCell(i, j) == TicTacToeGame.EMPTY) {
                    TicTacToeGame copy = game.copy();
                    copy.makeMove(i, j);
                    int score;
                    if (useAlphaBeta) {
                        score = minimaxAB(copy, 0, false, Integer.MIN_VALUE, Integer.MAX_VALUE);
                    } else {
                        score = minimax(copy, 0, false);
                    }
                    thoughtLog.add("  Evaluating move (" + i + "," + j + ") → score: " + formatScore(score));
                    if (score > bestScore) {
                        bestScore = score;
                        bestRow = i;
                        bestCol = j;
                    }
                }
            }
        }

        thoughtLog.add("───────────────");
        thoughtLog.add("✦ Best move: (" + bestRow + "," + bestCol + ") with score " + formatScore(bestScore));
        thoughtLog.add("  Nodes evaluated: " + nodesEvaluated);
        thoughtLog.add("");

        return new int[]{bestRow, bestCol};
    }

    private int minimax(TicTacToeGame game, int depth, boolean isMaximizing) {
        nodesEvaluated++;

        if (game.isGameOver() || depth >= maxDepth) {
            return evaluate(game, depth);
        }

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (game.getCell(i, j) == TicTacToeGame.EMPTY) {
                        TicTacToeGame copy = game.copy();
                        copy.makeMove(i, j);
                        best = Math.max(best, minimax(copy, depth + 1, false));
                    }
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (game.getCell(i, j) == TicTacToeGame.EMPTY) {
                        TicTacToeGame copy = game.copy();
                        copy.makeMove(i, j);
                        best = Math.min(best, minimax(copy, depth + 1, true));
                    }
                }
            }
            return best;
        }
    }

    private int minimaxAB(TicTacToeGame game, int depth, boolean isMaximizing, int alpha, int beta) {
        nodesEvaluated++;

        if (game.isGameOver() || depth >= maxDepth) {
            return evaluate(game, depth);
        }

        if (isMaximizing) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (game.getCell(i, j) == TicTacToeGame.EMPTY) {
                        TicTacToeGame copy = game.copy();
                        copy.makeMove(i, j);
                        best = Math.max(best, minimaxAB(copy, depth + 1, false, alpha, beta));
                        alpha = Math.max(alpha, best);
                        if (beta <= alpha) {
                            thoughtLog.add("    ✂ Pruning branch at (" + i + "," + j + "), depth=" + depth);
                            return best;
                        }
                    }
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (game.getCell(i, j) == TicTacToeGame.EMPTY) {
                        TicTacToeGame copy = game.copy();
                        copy.makeMove(i, j);
                        best = Math.min(best, minimaxAB(copy, depth + 1, true, alpha, beta));
                        beta = Math.min(beta, best);
                        if (beta <= alpha) {
                            thoughtLog.add("    ✂ Pruning branch at (" + i + "," + j + "), depth=" + depth);
                            return best;
                        }
                    }
                }
            }
            return best;
        }
    }

    private int evaluate(TicTacToeGame game, int depth) {
        if (game.getWinner() == TicTacToeGame.PLAYER_O) return 10 - depth;  // AI wins (prefer faster wins)
        if (game.getWinner() == TicTacToeGame.PLAYER_X) return depth - 10;  // Human wins
        return 0; // Draw
    }

    private String formatScore(int score) {
        if (score > 0) return "+" + score + " (AI advantage)";
        if (score < 0) return score + " (Human advantage)";
        return "0 (Neutral)";
    }
}
