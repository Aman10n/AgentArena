package com.agentarena.ui;

import com.agentarena.db.DatabaseManager;
import com.agentarena.engine.adversarial.*;
import javax.swing.*;
import java.awt.*;

public class AdversarialPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final TicTacToeGame game;
    private final MinimaxAgent agent;
    private final JButton[][] boardButtons;
    private final JTextArea brainLog;
    private final JSlider depthSlider;
    private final JCheckBox alphaBetaToggle;
    private final JLabel lblEfficiency, lblGameStatus;
    public AdversarialPanel() {
        game = new TicTacToeGame();
        agent = new MinimaxAgent(9, false);
        boardButtons = new JButton[3][3];

        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_DARK);

        // Left: Game board
        JPanel boardWrapper = new JPanel(new BorderLayout());
        boardWrapper.setBackground(Theme.BG_DARK);
        boardWrapper.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 12));

        JLabel boardTitle = new JLabel("Tic-Tac-Toe Arena");
        boardTitle.setFont(Theme.FONT_TITLE);
        boardTitle.setForeground(Theme.TEXT_PRIMARY);
        boardTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JPanel boardPanel = new JPanel(new GridLayout(3, 3, 6, 6));
        boardPanel.setBackground(Theme.BG_DARK);
        boardPanel.setPreferredSize(new Dimension(400, 400));

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                JButton btn = new JButton("");
                btn.setFont(Theme.FONT_GAME);
                btn.setBackground(Theme.BG_CARD);
                btn.setForeground(Theme.TEXT_PRIMARY);
                btn.setFocusPainted(false);
                btn.setBorderPainted(false);
                btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

                final int row = i, col = j;
                btn.addActionListener(e -> handlePlayerMove(row, col));
                boardButtons[i][j] = btn;
                boardPanel.add(btn);
            }
        }

        // Center the board
        JPanel boardCenter = new JPanel(new GridBagLayout());
        boardCenter.setBackground(Theme.BG_DARK);
        boardCenter.add(boardPanel);

        lblGameStatus = new JLabel("Your turn (X). Click a cell to play.");
        lblGameStatus.setFont(Theme.FONT_BODY);
        lblGameStatus.setForeground(Theme.ACCENT_INFO);
        lblGameStatus.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        boardWrapper.add(boardTitle, BorderLayout.NORTH);
        boardWrapper.add(boardCenter, BorderLayout.CENTER);
        boardWrapper.add(lblGameStatus, BorderLayout.SOUTH);

        // Right: Config + Brain Log
        JPanel rightPanel = new JPanel();
        rightPanel.setPreferredSize(new Dimension(340, 0));
        rightPanel.setBackground(Theme.BG_DARK);
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(24, 12, 24, 20));

        // Agent Config
        JLabel configTitle = new JLabel("Agent Configuration");
        configTitle.setFont(Theme.FONT_HEADING);
        configTitle.setForeground(Theme.TEXT_PRIMARY);
        configTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightPanel.add(configTitle);
        rightPanel.add(Box.createVerticalStrut(12));

        JLabel depthLabel = new JLabel("Search Depth (difficulty)");
        depthLabel.setFont(Theme.FONT_SMALL);
        depthLabel.setForeground(Theme.TEXT_SECONDARY);
        depthLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightPanel.add(depthLabel);
        rightPanel.add(Box.createVerticalStrut(4));

        depthSlider = new JSlider(1, 9, 9);
        depthSlider.setBackground(Theme.BG_DARK);
        depthSlider.setForeground(Theme.TEXT_PRIMARY);
        depthSlider.setMajorTickSpacing(2);
        depthSlider.setMinorTickSpacing(1);
        depthSlider.setPaintTicks(true);
        depthSlider.setPaintLabels(true);
        depthSlider.setFont(Theme.FONT_SMALL);
        depthSlider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        depthSlider.setAlignmentX(Component.LEFT_ALIGNMENT);
        depthSlider.addChangeListener(e -> agent.setMaxDepth(depthSlider.getValue()));
        rightPanel.add(depthSlider);
        rightPanel.add(Box.createVerticalStrut(12));

        alphaBetaToggle = new JCheckBox("Enable Alpha-Beta Pruning");
        alphaBetaToggle.setFont(Theme.FONT_BODY);
        alphaBetaToggle.setBackground(Theme.BG_DARK);
        alphaBetaToggle.setForeground(Theme.TEXT_PRIMARY);
        alphaBetaToggle.setFocusPainted(false);
        alphaBetaToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        alphaBetaToggle.addActionListener(e -> agent.setUseAlphaBeta(alphaBetaToggle.isSelected()));
        rightPanel.add(alphaBetaToggle);
        rightPanel.add(Box.createVerticalStrut(8));

        JButton btnNewGame = Theme.createStyledButton("🔄 New Game", Theme.ACCENT_PRIMARY);
        btnNewGame.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnNewGame.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnNewGame.addActionListener(e -> resetGame());
        rightPanel.add(btnNewGame);
        rightPanel.add(Box.createVerticalStrut(20));

        // Brain Log
        JLabel brainTitle = new JLabel("🧠 Agent Brain Log");
        brainTitle.setFont(Theme.FONT_HEADING);
        brainTitle.setForeground(Theme.TEXT_PRIMARY);
        brainTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightPanel.add(brainTitle);
        rightPanel.add(Box.createVerticalStrut(8));

        brainLog = new JTextArea();
        brainLog.setFont(Theme.FONT_MONO);
        brainLog.setBackground(Theme.BG_CONSOLE);
        brainLog.setForeground(Theme.ACCENT_INFO);
        brainLog.setCaretColor(Theme.ACCENT_INFO);
        brainLog.setEditable(false);
        brainLog.setLineWrap(true);
        brainLog.setWrapStyleWord(true);
        brainLog.setText("[BRAIN] Agent initialized. Waiting for your move...\n");

        JScrollPane brainScroll = new JScrollPane(brainLog);
        brainScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        brainScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightPanel.add(brainScroll);
        rightPanel.add(Box.createVerticalStrut(12));

        // Efficiency
        lblEfficiency = new JLabel("Nodes checked: -");
        lblEfficiency.setFont(Theme.FONT_MONO);
        lblEfficiency.setForeground(Theme.ACCENT_WARNING);
        lblEfficiency.setAlignmentX(Component.LEFT_ALIGNMENT);
        rightPanel.add(lblEfficiency);

        add(boardWrapper, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }

    private void handlePlayerMove(int row, int col) {
        if (game.isGameOver() || game.getCurrentPlayer() != TicTacToeGame.PLAYER_X) return;

        if (!game.makeMove(row, col)) return;
        updateBoard();

        if (game.isGameOver()) {
            endGame();
            return;
        }

        // AI turn – run the minimax search on a background thread to keep the UI responsive
        lblGameStatus.setText("AI is thinking...");
        lblGameStatus.setForeground(Theme.ACCENT_WARNING);

        // Disable board buttons while AI is thinking
        for (JButton[] btnRow : boardButtons)
            for (JButton btn : btnRow) btn.setEnabled(false);

        SwingWorker<int[], Void> aiWorker = new SwingWorker<>() {
            @Override
            protected int[] doInBackground() {
                // Heavy minimax computation runs here – off the EDT
                return agent.getBestMove(game);
            }

            @Override
            protected void done() {
                try {
                    int[] move = get();

                    // Append brain log (back on the EDT)
                    for (String line : agent.getThoughtLog()) {
                        brainLog.append(line + "\n");
                    }
                    brainLog.setCaretPosition(brainLog.getDocument().getLength());

                    game.makeMove(move[0], move[1]);
                    updateBoard();

                    lblEfficiency.setText("Nodes checked: " + agent.getNodesEvaluated());

                    if (game.isGameOver()) {
                        endGame();
                    } else {
                        lblGameStatus.setText("Your turn (X). Click a cell to play.");
                        lblGameStatus.setForeground(Theme.ACCENT_INFO);
                    }
                } catch (Exception ex) {
                    lblGameStatus.setText("AI error: " + ex.getMessage());
                } finally {
                    // Re-enable board buttons after AI move
                    for (JButton[] btnRow : boardButtons)
                        for (JButton btn : btnRow) btn.setEnabled(true);
                }
            }
        };
        aiWorker.execute();
    }

    private void updateBoard() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int cell = game.getCell(i, j);
                if (cell == TicTacToeGame.PLAYER_X) {
                    boardButtons[i][j].setText("X");
                    boardButtons[i][j].setForeground(Theme.ACCENT_INFO);
                } else if (cell == TicTacToeGame.PLAYER_O) {
                    boardButtons[i][j].setText("O");
                    boardButtons[i][j].setForeground(Theme.ACCENT_DANGER);
                } else {
                    boardButtons[i][j].setText("");
                }
            }
        }
    }

    private void endGame() {
        int winner = game.getWinner();
        String status;
        String successStatus;
        if (winner == TicTacToeGame.PLAYER_X) {
            status = "You win! 🎉";
            successStatus = "Lost Game";
            lblGameStatus.setForeground(Theme.ACCENT_SUCCESS);
        } else if (winner == TicTacToeGame.PLAYER_O) {
            status = "AI wins! 🤖";
            successStatus = "Won Game";
            lblGameStatus.setForeground(Theme.ACCENT_DANGER);
        } else {
            status = "It's a draw! 🤝";
            successStatus = "Draw";
            lblGameStatus.setForeground(Theme.ACCENT_WARNING);
        }
        lblGameStatus.setText(status + " - Click 'New Game' to play again.");
        brainLog.append("[RESULT] " + status + "\n\n");

        // Log to DB
        String algo = alphaBetaToggle.isSelected() ? "Minimax+AB" : "Minimax";
        DatabaseManager.getInstance().logRun("Tic-Tac-Toe", algo, successStatus, agent.getNodesEvaluated(), 0, 0);
    }

    private void resetGame() {
        game.reset();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                boardButtons[i][j].setText("");
                boardButtons[i][j].setForeground(Theme.TEXT_PRIMARY);
            }
        }
        brainLog.setText("[BRAIN] New game started. Your turn (X).\n");
        lblEfficiency.setText("Nodes checked: -");
        lblGameStatus.setText("Your turn (X). Click a cell to play.");
        lblGameStatus.setForeground(Theme.ACCENT_INFO);
    }
}
