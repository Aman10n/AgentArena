package com.agentarena.ui;

import com.agentarena.db.DatabaseManager;
import com.agentarena.engine.pathfinding.*;
import com.agentarena.engine.pathfinding.Grid.CellType;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class PathfindingPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final Grid grid;
    private final GridCanvas canvas;
    private final JComboBox<String> algoCombo;
    private final JToggleButton modeToggle;
    private JLabel lblTime, lblCost, lblNodes, lblStatus;
    private boolean isDrawing = false;
    private boolean isSettingStart = false, isSettingGoal = false, isSettingTarget = false;
    // Per-algorithm explored color – set before animation starts
    private java.awt.Color currentExploredColor = Theme.GRID_EXPLORED_BFS;

    public PathfindingPanel() {
        grid = new Grid(30, 30);
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_DARK);

        // Initialize labels early so lambdas can reference them
        lblTime = new JLabel("-");
        lblCost = new JLabel("-");
        lblNodes = new JLabel("-");
        lblStatus = new JLabel("Draw walls by clicking and dragging on the grid.");

        // Grid canvas
        canvas = new GridCanvas();
        JPanel canvasWrapper = new JPanel(new BorderLayout());
        canvasWrapper.setBackground(Theme.BG_DARK);
        canvasWrapper.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 8));
        canvasWrapper.add(canvas, BorderLayout.CENTER);

        // Control panel
        JPanel controlPanel = new JPanel();
        controlPanel.setPreferredSize(new Dimension(280, 0));
        controlPanel.setBackground(Theme.BG_DARK);
        controlPanel.setLayout(new BoxLayout(controlPanel, BoxLayout.Y_AXIS));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(16, 8, 16, 20));

        // Title
        JLabel title = new JLabel("Pathfinding Engine");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(title);
        controlPanel.add(Box.createVerticalStrut(20));

        // Algorithm selector
        JLabel algoLabel = new JLabel("Algorithm");
        algoLabel.setFont(Theme.FONT_BODY);
        algoLabel.setForeground(Theme.TEXT_SECONDARY);
        algoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(algoLabel);
        controlPanel.add(Box.createVerticalStrut(4));

        algoCombo = new JComboBox<>(new String[]{"BFS (Breadth-First)", "DFS (Depth-First)", "Uniform Cost Search", "A* Search"});
        algoCombo.setFont(Theme.FONT_BODY);
        algoCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        algoCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(algoCombo);
        controlPanel.add(Box.createVerticalStrut(16));

        // Mode toggle
        JLabel modeLabel = new JLabel("Search Mode");
        modeLabel.setFont(Theme.FONT_BODY);
        modeLabel.setForeground(Theme.TEXT_SECONDARY);
        modeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(modeLabel);
        controlPanel.add(Box.createVerticalStrut(4));

        modeToggle = new JToggleButton("Single Target");
        modeToggle.setFont(Theme.FONT_BUTTON);
        modeToggle.setBackground(Theme.BG_CARD);
        modeToggle.setForeground(Theme.TEXT_PRIMARY);
        modeToggle.setFocusPainted(false);
        modeToggle.setAlignmentX(Component.LEFT_ALIGNMENT);
        modeToggle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        modeToggle.addActionListener(e -> {
            modeToggle.setText(modeToggle.isSelected() ? "Multi-Target Heuristic" : "Single Target");
        });
        controlPanel.add(modeToggle);
        controlPanel.add(Box.createVerticalStrut(20));

        // Grid editing controls
        JLabel editLabel = new JLabel("Grid Controls");
        editLabel.setFont(Theme.FONT_BODY);
        editLabel.setForeground(Theme.TEXT_SECONDARY);
        editLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(editLabel);
        controlPanel.add(Box.createVerticalStrut(4));

        JButton btnSetStart = Theme.createStyledButton("Set Start ●", Theme.ACCENT_SUCCESS);
        btnSetStart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnSetStart.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSetStart.addActionListener(e -> {
            isSettingStart = true;
            isSettingGoal = false;
            isSettingTarget = false;
            lblStatus.setText("Click grid to set START position...");
        });

        JButton btnSetGoal = Theme.createStyledButton("Set Goal ◆", Theme.ACCENT_DANGER);
        btnSetGoal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnSetGoal.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSetGoal.addActionListener(e -> {
            isSettingGoal = true;
            isSettingStart = false;
            isSettingTarget = false;
            lblStatus.setText("Click grid to set GOAL position...");
        });

        JButton btnAddTarget = Theme.createStyledButton("Add Target +", Theme.ACCENT_WARNING);
        btnAddTarget.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnAddTarget.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAddTarget.addActionListener(e -> {
            isSettingTarget = true;
            isSettingStart = false;
            isSettingGoal = false;
            lblStatus.setText("Click grid to place a TARGET node...");
        });

        controlPanel.add(btnSetStart);
        controlPanel.add(Box.createVerticalStrut(4));
        controlPanel.add(btnSetGoal);
        controlPanel.add(Box.createVerticalStrut(4));
        controlPanel.add(btnAddTarget);
        controlPanel.add(Box.createVerticalStrut(20));

        // Action buttons
        JLabel actLabel = new JLabel("Actions");
        actLabel.setFont(Theme.FONT_BODY);
        actLabel.setForeground(Theme.TEXT_SECONDARY);
        actLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(actLabel);
        controlPanel.add(Box.createVerticalStrut(4));

        JButton btnRun = Theme.createStyledButton("▶ Run Agent", Theme.ACCENT_PRIMARY);
        btnRun.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnRun.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnRun.addActionListener(e -> runAgent());

        JButton btnClear = Theme.createStyledButton("Clear Path", Theme.BG_CARD);
        btnClear.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnClear.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnClear.addActionListener(e -> {
            grid.clearPath();
            canvas.repaint();
            lblTime.setText("-");
            lblCost.setText("-");
            lblNodes.setText("-");
            lblStatus.setText("Path cleared.");
        });

        JButton btnReset = Theme.createStyledButton("Reset Grid", Theme.BG_CARD);
        btnReset.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnReset.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReset.addActionListener(e -> {
            grid.reset();
            canvas.repaint();
            lblTime.setText("-");
            lblCost.setText("-");
            lblNodes.setText("-");
            lblStatus.setText("Grid reset to empty.");
        });

        JButton btnClearTargets = Theme.createStyledButton("Clear Targets", Theme.BG_CARD);
        btnClearTargets.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnClearTargets.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnClearTargets.addActionListener(e -> {
            grid.removeTargets();
            canvas.repaint();
            lblStatus.setText("All targets removed.");
        });

        controlPanel.add(btnRun);
        controlPanel.add(Box.createVerticalStrut(4));
        controlPanel.add(btnClear);
        controlPanel.add(Box.createVerticalStrut(4));
        controlPanel.add(btnReset);
        controlPanel.add(Box.createVerticalStrut(4));
        controlPanel.add(btnClearTargets);
        controlPanel.add(Box.createVerticalStrut(24));

        // Metrics
        JLabel metricsLabel = new JLabel("Live Metrics");
        metricsLabel.setFont(Theme.FONT_HEADING);
        metricsLabel.setForeground(Theme.TEXT_PRIMARY);
        metricsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(metricsLabel);
        controlPanel.add(Box.createVerticalStrut(8));

        JPanel metricsCard = new JPanel();
        metricsCard.setLayout(new GridLayout(3, 2, 8, 8));
        metricsCard.setBackground(Theme.BG_CARD);
        metricsCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));
        metricsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        metricsCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lt = new JLabel("Time (ms):");
        lt.setFont(Theme.FONT_SMALL);
        lt.setForeground(Theme.TEXT_SECONDARY);
        lblTime.setFont(Theme.FONT_MONO_BOLD);
        lblTime.setForeground(Theme.ACCENT_INFO);

        JLabel lc = new JLabel("Path Cost:");
        lc.setFont(Theme.FONT_SMALL);
        lc.setForeground(Theme.TEXT_SECONDARY);
        lblCost.setFont(Theme.FONT_MONO_BOLD);
        lblCost.setForeground(Theme.ACCENT_WARNING);

        JLabel ln = new JLabel("Nodes Expanded:");
        ln.setFont(Theme.FONT_SMALL);
        ln.setForeground(Theme.TEXT_SECONDARY);
        lblNodes.setFont(Theme.FONT_MONO_BOLD);
        lblNodes.setForeground(Theme.ACCENT_SUCCESS);

        metricsCard.add(lt);
        metricsCard.add(lblTime);
        metricsCard.add(lc);
        metricsCard.add(lblCost);
        metricsCard.add(ln);
        metricsCard.add(lblNodes);

        controlPanel.add(metricsCard);
        controlPanel.add(Box.createVerticalStrut(12));

        // Status line
        lblStatus.setFont(Theme.FONT_SMALL);
        lblStatus.setForeground(Theme.TEXT_MUTED);
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);
        controlPanel.add(lblStatus);

        // Glue
        controlPanel.add(Box.createVerticalGlue());

        add(canvasWrapper, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.EAST);
    }

    private void runAgent() {
        grid.clearPath();
        canvas.repaint();

        String algo = (String) algoCombo.getSelectedItem();
        boolean isMultiTarget = modeToggle.isSelected();
        long startTime = System.nanoTime();

        SwingWorker<Void, int[]> worker = new SwingWorker<>() {
            java.util.List<int[]> explored;
            java.util.List<int[]> path;
            int nodesExp = 0;
            double cost = 0;
            boolean found = false;

            @Override
            protected Void doInBackground() {
                if (isMultiTarget) {
                    // TSP Mode: visit all target nodes
                    java.util.List<int[]> targets = grid.getTargets();
                    if (targets.isEmpty()) {
                        found = false;
                        explored = new java.util.ArrayList<>();
                        path = new java.util.ArrayList<>();
                        return null;
                    }
                    TSPSolver tsp = new TSPSolver();
                    found = tsp.solve(grid, targets, algo);
                    explored = tsp.getAllExplored();
                    path = tsp.getFullPath();
                    nodesExp = tsp.getTotalNodesExpanded();
                    cost = tsp.getTotalCost();
                } else {
                    // Standard single-target mode
                    if (algo.startsWith("BFS")) {
                        BFS bfs = new BFS();
                        found = bfs.solve(grid);
                        explored = bfs.getExplored();
                        path = bfs.getPath();
                        nodesExp = bfs.getNodesExpanded();
                        cost = found ? path.size() - 1 : 0;
                    } else if (algo.startsWith("DFS")) {
                        DFS dfs = new DFS();
                        found = dfs.solve(grid);
                        explored = dfs.getExplored();
                        path = dfs.getPath();
                        nodesExp = dfs.getNodesExpanded();
                        cost = found ? path.size() - 1 : 0;
                    } else if (algo.startsWith("Uniform")) {
                        UniformCost ucs = new UniformCost();
                        found = ucs.solve(grid);
                        explored = ucs.getExplored();
                        path = ucs.getPath();
                        nodesExp = ucs.getNodesExpanded();
                        cost = ucs.getTotalCost();
                    } else {
                        AStar astar = new AStar();
                        found = astar.solve(grid);
                        explored = astar.getExplored();
                        path = astar.getPath();
                        nodesExp = astar.getNodesExpanded();
                        cost = astar.getTotalCost();
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                long elapsed = (System.nanoTime() - startTime) / 1_000_000;

                if (explored == null || explored.isEmpty()) {
                    if (isMultiTarget && grid.getTargets().isEmpty()) {
                        lblStatus.setText("No targets placed! Use 'Add Target' first.");
                    } else {
                        lblStatus.setText("No path exists.");
                    }
                    lblTime.setText(elapsed + " ms");
                    lblCost.setText("0");
                    lblNodes.setText("0");
                    return;
                }

                // Choose explored color based on selected algorithm
                if (algo.startsWith("BFS"))    currentExploredColor = Theme.GRID_EXPLORED_BFS;
                else if (algo.startsWith("DFS")) currentExploredColor = Theme.GRID_EXPLORED_DFS;
                else if (algo.startsWith("Uniform")) currentExploredColor = Theme.GRID_EXPLORED_UCS;
                else                             currentExploredColor = Theme.GRID_EXPLORED_AST;

                // Dynamic batch size: target ~100 animation frames so the
                // animation always lasts ~1.5 s regardless of node count.
                // DFS with 80 nodes → batch=1 (80 frames @ 16ms = 1.3s)
                // UCS with 1400 nodes → batch=14 (100 frames @ 16ms = 1.6s)
                final int batch = Math.max(1, explored.size() / 100);
                Timer timer = new Timer(16, null);
                final int[] idx = {0};
                timer.addActionListener(e2 -> {
                    for (int k = 0; k < batch && idx[0] < explored.size(); k++) {
                        int[] cell = explored.get(idx[0]);
                        CellType ct = grid.getCell(cell[0], cell[1]);
                        if (ct != CellType.START && ct != CellType.GOAL && ct != CellType.MULTI_TARGET) {
                            grid.setCell(cell[0], cell[1], CellType.EXPLORED);
                        }
                        idx[0]++;
                    }
                    canvas.repaint();
                    if (idx[0] >= explored.size()) {
                        timer.stop();
                        // Paint final path on top of explored region
                        if (found && path != null) {
                            for (int[] cell : path) {
                                CellType ct = grid.getCell(cell[0], cell[1]);
                                if (ct != CellType.START && ct != CellType.GOAL && ct != CellType.MULTI_TARGET) {
                                    grid.setCell(cell[0], cell[1], CellType.PATH);
                                }
                            }
                        }
                        canvas.repaint();
                    }
                });
                timer.start();

                lblTime.setText(elapsed + " ms");
                lblCost.setText(String.format("%.0f", cost));
                lblNodes.setText(String.valueOf(nodesExp));
                String modeStr = isMultiTarget ? "TSP-" + algo.split(" ")[0] : algo;
                lblStatus.setText(found ? "Path found! (" + modeStr + ")" : "No path exists.");

                // Log to DB with actual algo name
                String algoShort = algo.split(" ")[0];
                String env = isMultiTarget ? "TSP" : "Maze";
                DatabaseManager.getInstance().logRun(env, algoShort, found ? "Reached Goal" : "No Path", nodesExp, cost, elapsed);
            }
        };
        worker.execute();
    }

    // Inner class: Grid Canvas
    private class GridCanvas extends JPanel {
        private static final long serialVersionUID = 1L;

        GridCanvas() {
            setBackground(Theme.BG_DARK);
            setPreferredSize(new Dimension(650, 650));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    int cellSize = Math.min(getWidth(), getHeight()) / grid.getCols();
                    if (cellSize <= 0) return;
                    int c = e.getX() / cellSize;
                    int r = e.getY() / cellSize;

                    if (isSettingStart) {
                        if (grid.isWalkable(r, c)
                                && grid.getCell(r, c) != CellType.GOAL
                                && grid.getCell(r, c) != CellType.MULTI_TARGET) {
                            grid.setStart(r, c);
                            isSettingStart = false;
                            lblStatus.setText("Start set to (" + r + ", " + c + ")");
                        }
                    } else if (isSettingGoal) {
                        if (grid.isWalkable(r, c)
                                && grid.getCell(r, c) != CellType.START
                                && grid.getCell(r, c) != CellType.MULTI_TARGET) {
                            grid.setGoal(r, c);
                            isSettingGoal = false;
                            lblStatus.setText("Goal set to (" + r + ", " + c + ")");
                        }
                    } else if (isSettingTarget) {
                        if (grid.getCell(r, c) == CellType.EMPTY) {
                            grid.addTarget(r, c);
                            lblStatus.setText("Target added at (" + r + ", " + c + "). Click more or run agent.");
                        }
                    } else {
                        isDrawing = true;
                        grid.toggleWall(r, c);
                    }
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    isDrawing = false;
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (isDrawing) {
                        int cellSize = Math.min(getWidth(), getHeight()) / grid.getCols();
                        if (cellSize <= 0) return;
                        int c = e.getX() / cellSize;
                        int r = e.getY() / cellSize;
                        grid.setWall(r, c);
                        repaint();
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cellSize = Math.min(getWidth(), getHeight()) / grid.getCols();
            if (cellSize <= 0) return;

            for (int r = 0; r < grid.getRows(); r++) {
                for (int c = 0; c < grid.getCols(); c++) {
                    int x = c * cellSize;
                    int y = r * cellSize;

                    CellType type = grid.getCell(r, c);
                    switch (type) {
                        case WALL -> g2.setColor(Theme.GRID_WALL);
                        case START -> g2.setColor(Theme.GRID_START);
                        case GOAL -> g2.setColor(Theme.GRID_GOAL);
                        case EXPLORED -> g2.setColor(currentExploredColor);
                        case PATH -> g2.setColor(Theme.GRID_PATH);
                        case MULTI_TARGET -> g2.setColor(Theme.ACCENT_SECONDARY);
                        default -> g2.setColor(Theme.GRID_EMPTY);
                    }
                    g2.fillRect(x + 1, y + 1, cellSize - 2, cellSize - 2);

                    // Border
                    g2.setColor(Theme.GRID_BORDER);
                    g2.drawRect(x, y, cellSize, cellSize);
                }
            }
        }
    }
}
