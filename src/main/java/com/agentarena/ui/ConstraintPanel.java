package com.agentarena.ui;

import com.agentarena.db.DatabaseManager;
import com.agentarena.engine.constraint.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class ConstraintPanel extends JPanel {
    private static final long serialVersionUID = 1L;


    public ConstraintPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARK);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BUTTON);
        tabs.setBackground(Theme.BG_DARK);

        tabs.addTab("🎨 Graph Coloring", createGraphColoringTab());
        tabs.addTab("🔢 Cryptarithmetic", createCryptarithmeticTab());

        add(tabs, BorderLayout.CENTER);
    }

    // ──────── TAB 1: GRAPH COLORING ────────
    private JPanel createGraphColoringTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        // Predefined graph: 6 nodes (like map coloring)
        String[] nodeLabels = {"A", "B", "C", "D", "E", "F"};
        int[][] nodePositions = {
            {200, 60}, {80, 180}, {320, 180},
            {120, 340}, {280, 340}, {200, 460}
        };
        List<int[]> edges = new ArrayList<>();
        edges.add(new int[]{0, 1}); edges.add(new int[]{0, 2});
        edges.add(new int[]{1, 2}); edges.add(new int[]{1, 3});
        edges.add(new int[]{2, 4}); edges.add(new int[]{3, 4});
        edges.add(new int[]{3, 5}); edges.add(new int[]{4, 5});

        Color[] palette = {
            new Color(239, 68, 68),   // Red
            new Color(34, 197, 94),   // Green
            new Color(56, 189, 248),  // Blue
            new Color(250, 204, 21),  // Yellow
        };
        String[] colorNames = {"Red", "Green", "Blue", "Yellow"};

        int[] nodeColors = new int[6];
        Arrays.fill(nodeColors, -1);

        // Graph visualizer
        JPanel graphCanvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw edges
                g2.setColor(Theme.BORDER_COLOR);
                g2.setStroke(new BasicStroke(2));
                for (int[] edge : edges) {
                    int[] p1 = nodePositions[edge[0]];
                    int[] p2 = nodePositions[edge[1]];
                    g2.drawLine(p1[0], p1[1], p2[0], p2[1]);
                }

                // Draw nodes
                int nodeRadius = 28;
                for (int i = 0; i < nodePositions.length; i++) {
                    int x = nodePositions[i][0] - nodeRadius;
                    int y = nodePositions[i][1] - nodeRadius;
                    int size = nodeRadius * 2;

                    if (nodeColors[i] >= 0) {
                        g2.setColor(palette[nodeColors[i]]);
                    } else {
                        g2.setColor(Theme.BG_CARD);
                    }
                    g2.fillOval(x, y, size, size);

                    g2.setColor(Theme.TEXT_PRIMARY);
                    g2.setStroke(new BasicStroke(2));
                    g2.drawOval(x, y, size, size);

                    // Label
                    g2.setFont(Theme.FONT_HEADING);
                    FontMetrics fm = g2.getFontMetrics();
                    int tw = fm.stringWidth(nodeLabels[i]);
                    g2.drawString(nodeLabels[i], nodePositions[i][0] - tw / 2, nodePositions[i][1] + fm.getAscent() / 2 - 2);
                }
            }
        };
        graphCanvas.setBackground(Theme.BG_DARK);
        graphCanvas.setPreferredSize(new Dimension(500, 540));

        // Mouse click on nodes
        graphCanvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                for (int i = 0; i < nodePositions.length; i++) {
                    int dx = e.getX() - nodePositions[i][0];
                    int dy = e.getY() - nodePositions[i][1];
                    if (Math.sqrt(dx * dx + dy * dy) <= 28) {
                        // Cycle colors
                        nodeColors[i] = (nodeColors[i] + 1) % palette.length;
                        graphCanvas.repaint();
                        break;
                    }
                }
            }
        });

        // Controls
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBackground(Theme.BG_DARK);
        controlPanel.setPreferredSize(new Dimension(280, 0));

        JLabel ctrlTitle = new JLabel("Graph Coloring CSP");
        ctrlTitle.setFont(Theme.FONT_HEADING);
        ctrlTitle.setForeground(Theme.TEXT_PRIMARY);
        ctrlTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(ctrlTitle);
        controlPanel.add(Box.createVerticalStrut(12));

        JLabel instr = new JLabel("<html>Click nodes to manually color them.<br>Or click Auto-Solve for the AI.</html>");
        instr.setFont(Theme.FONT_BODY);
        instr.setForeground(Theme.TEXT_SECONDARY);
        instr.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(instr);
        controlPanel.add(Box.createVerticalStrut(16));

        JButton btnAutoSolve = Theme.createStyledButton("🤖 Auto-Solve", Theme.ACCENT_PRIMARY);
        btnAutoSolve.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnAutoSolve.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblResult = new JLabel("");
        lblResult.setFont(Theme.FONT_MONO);
        lblResult.setForeground(Theme.ACCENT_SUCCESS);
        lblResult.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnAutoSolve.addActionListener(e -> {
            GraphColoringSolver solver = new GraphColoringSolver(6, edges, 4);
            long start = System.nanoTime();
            boolean solved = solver.solve();
            long elapsed = (System.nanoTime() - start) / 1_000_000;

            if (solved) {
                int[] sol = solver.getSolution();
                System.arraycopy(sol, 0, nodeColors, 0, 6);
                graphCanvas.repaint();
                lblResult.setText("<html>Solved! Nodes eval: " + solver.getNodesEvaluated() + "<br>Time: " + elapsed + " ms</html>");
                DatabaseManager.getInstance().logRun("Graph Coloring", "CSP-Backtrack", "Solved", solver.getNodesEvaluated(), 0, elapsed);
            } else {
                lblResult.setText("No solution found.");
            }
        });

        JButton btnClearColors = Theme.createStyledButton("Clear Colors", Theme.BG_CARD);
        btnClearColors.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnClearColors.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnClearColors.addActionListener(e -> {
            Arrays.fill(nodeColors, -1);
            graphCanvas.repaint();
            lblResult.setText("");
        });

        controlPanel.add(btnAutoSolve);
        controlPanel.add(Box.createVerticalStrut(8));
        controlPanel.add(btnClearColors);
        controlPanel.add(Box.createVerticalStrut(16));
        controlPanel.add(lblResult);
        controlPanel.add(Box.createVerticalGlue());

        panel.add(graphCanvas, BorderLayout.CENTER);
        panel.add(controlPanel, BorderLayout.EAST);
        return panel;
    }

    // ──────── TAB 2: CRYPTARITHMETIC ────────
    private JPanel createCryptarithmeticTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(Theme.BG_DARK);
        panel.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        // Center: Input area
        JPanel inputArea = new JPanel();
        inputArea.setLayout(new BoxLayout(inputArea, BoxLayout.Y_AXIS));
        inputArea.setBackground(Theme.BG_DARK);

        JLabel title = new JLabel("Cryptarithmetic Solver");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputArea.add(title);
        inputArea.add(Box.createVerticalStrut(8));

        JLabel subtitle = new JLabel("Enter a word addition puzzle where each letter represents a unique digit");
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(Theme.TEXT_SECONDARY);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputArea.add(subtitle);
        inputArea.add(Box.createVerticalStrut(30));

        // Puzzle input
        JPanel puzzlePanel = new JPanel();
        puzzlePanel.setLayout(new BoxLayout(puzzlePanel, BoxLayout.Y_AXIS));
        puzzlePanel.setBackground(Theme.BG_CARD);
        puzzlePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(30, 40, 30, 40)
        ));
        puzzlePanel.setMaximumSize(new Dimension(400, 260));
        puzzlePanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField field1 = createWordField("SEND");
        JLabel plusLabel = new JLabel("+");
        plusLabel.setFont(Theme.FONT_METRIC);
        plusLabel.setForeground(Theme.TEXT_SECONDARY);
        plusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField field2 = createWordField("MORE");

        // Line separator
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.TEXT_SECONDARY);
        sep.setMaximumSize(new Dimension(300, 2));
        sep.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField field3 = createWordField("MONEY");

        puzzlePanel.add(field1);
        puzzlePanel.add(Box.createVerticalStrut(6));
        puzzlePanel.add(plusLabel);
        puzzlePanel.add(Box.createVerticalStrut(6));
        puzzlePanel.add(field2);
        puzzlePanel.add(Box.createVerticalStrut(8));
        puzzlePanel.add(sep);
        puzzlePanel.add(Box.createVerticalStrut(8));
        puzzlePanel.add(field3);

        inputArea.add(puzzlePanel);
        inputArea.add(Box.createVerticalStrut(20));

        // Solve button
        JButton btnSolve = Theme.createStyledButton("⚡ Solve", Theme.ACCENT_PRIMARY);
        btnSolve.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnSolve.setPreferredSize(new Dimension(200, 44));
        inputArea.add(btnSolve);
        inputArea.add(Box.createVerticalStrut(20));

        // Results
        JLabel resultTitle = new JLabel("Solution Mapping");
        resultTitle.setFont(Theme.FONT_HEADING);
        resultTitle.setForeground(Theme.TEXT_PRIMARY);
        resultTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputArea.add(resultTitle);
        inputArea.add(Box.createVerticalStrut(8));

        DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Letter", "Digit"}, 0);
        JTable resultTable = new JTable(tableModel);
        resultTable.setFont(Theme.FONT_MONO);
        resultTable.setBackground(Theme.BG_CARD);
        resultTable.setForeground(Theme.TEXT_PRIMARY);
        resultTable.setGridColor(Theme.BORDER_COLOR);
        resultTable.setRowHeight(28);
        resultTable.getTableHeader().setFont(Theme.FONT_BUTTON);
        resultTable.getTableHeader().setBackground(Theme.BG_SIDEBAR);
        resultTable.getTableHeader().setForeground(Theme.TEXT_PRIMARY);

        JScrollPane tableScroll = new JScrollPane(resultTable);
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        tableScroll.setMaximumSize(new Dimension(400, 250));
        tableScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputArea.add(tableScroll);
        inputArea.add(Box.createVerticalStrut(8));

        JLabel lblStatus = new JLabel("");
        lblStatus.setFont(Theme.FONT_MONO);
        lblStatus.setForeground(Theme.ACCENT_SUCCESS);
        lblStatus.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputArea.add(lblStatus);

        btnSolve.addActionListener(e -> {
            String w1 = field1.getText().trim().toUpperCase();
            String w2 = field2.getText().trim().toUpperCase();
            String w3 = field3.getText().trim().toUpperCase();

            if (w1.isEmpty() || w2.isEmpty() || w3.isEmpty()) {
                lblStatus.setText("Please fill all fields.");
                lblStatus.setForeground(Theme.ACCENT_DANGER);
                return;
            }

            if (!w1.matches("[A-Z]+") || !w2.matches("[A-Z]+") || !w3.matches("[A-Z]+")) {
                lblStatus.setText("Use letters A-Z only.");
                lblStatus.setForeground(Theme.ACCENT_DANGER);
                return;
            }

            CryptarithmeticSolver solver = new CryptarithmeticSolver(w1, w2, w3);
            long start = System.nanoTime();
            boolean solved = solver.solve();
            long elapsed = (System.nanoTime() - start) / 1_000_000;

            tableModel.setRowCount(0);
            if (solved) {
                Map<Character, Integer> sol = solver.getSolution();
                for (Map.Entry<Character, Integer> entry : sol.entrySet()) {
                    tableModel.addRow(new Object[]{String.valueOf(entry.getKey()), entry.getValue()});
                }

                // Show the numeric equation
                StringBuilder sb = new StringBuilder();
                sb.append(wordToNum(w1, sol)).append(" + ").append(wordToNum(w2, sol)).append(" = ").append(wordToNum(w3, sol));
                lblStatus.setText("✓ Solved! " + sb + " | Nodes: " + solver.getNodesEvaluated() + " | " + elapsed + " ms");
                lblStatus.setForeground(Theme.ACCENT_SUCCESS);

                DatabaseManager.getInstance().logRun("Cryptarithmetic", "CSP-Backtrack", "Solved", solver.getNodesEvaluated(), 0, elapsed);
            } else {
                lblStatus.setText("✗ No valid solution exists for this puzzle.");
                lblStatus.setForeground(Theme.ACCENT_DANGER);
                DatabaseManager.getInstance().logRun("Cryptarithmetic", "CSP-Backtrack", "No Solution", solver.getNodesEvaluated(), 0, elapsed);
            }
        });

        // Wrap in scroll pane for safety
        JScrollPane mainScroll = new JScrollPane(inputArea);
        mainScroll.setBorder(null);
        mainScroll.setBackground(Theme.BG_DARK);
        mainScroll.getViewport().setBackground(Theme.BG_DARK);

        panel.add(mainScroll, BorderLayout.CENTER);
        return panel;
    }

    private JTextField createWordField(String defaultText) {
        JTextField field = new JTextField(defaultText);
        field.setFont(Theme.FONT_METRIC);
        field.setHorizontalAlignment(JTextField.CENTER);
        field.setBackground(Theme.BG_CONSOLE);
        field.setForeground(Theme.ACCENT_INFO);
        field.setCaretColor(Theme.ACCENT_INFO);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        field.setMaximumSize(new Dimension(300, 60));
        field.setAlignmentX(Component.CENTER_ALIGNMENT);
        return field;
    }

    private String wordToNum(String word, Map<Character, Integer> sol) {
        StringBuilder sb = new StringBuilder();
        for (char c : word.toCharArray()) {
            sb.append(sol.getOrDefault(c, 0));
        }
        return sb.toString();
    }
}
