package com.agentarena.ui;

import com.agentarena.db.DatabaseManager;
import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private JPanel metricsPanel;
    private JTextArea consoleArea;
    private MainFrame mainFrame;

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Title
        JLabel title = new JLabel("Command Dashboard");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // Metrics row
        metricsPanel = new JPanel(new GridLayout(1, 3, 16, 0));
        metricsPanel.setBackground(Theme.BG_DARK);
        metricsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        refreshStats();

        // Console
        JLabel consoleLabel = new JLabel("System Status Console");
        consoleLabel.setFont(Theme.FONT_HEADING);
        consoleLabel.setForeground(Theme.TEXT_PRIMARY);
        consoleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 8, 0));

        consoleArea = new JTextArea();
        consoleArea.setFont(Theme.FONT_MONO);
        consoleArea.setBackground(Theme.BG_CONSOLE);
        consoleArea.setForeground(Theme.ACCENT_SUCCESS);
        consoleArea.setCaretColor(Theme.ACCENT_SUCCESS);
        consoleArea.setEditable(false);
        consoleArea.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        consoleArea.setLineWrap(true);
        consoleArea.setWrapStyleWord(true);

        // Print startup logs
        appendLog("[SYSTEM] Agent Arena v1.0.0 initializing...");
        appendLog("[ENGINE] AI pathfinding module loaded.");
        appendLog("[ENGINE] Minimax adversarial module loaded.");
        appendLog("[ENGINE] CSP constraint solver loaded.");
        DatabaseManager db = DatabaseManager.getInstance();
        if (db.isConnected()) {
            appendLog("[DATABASE] MySQL connection established - agent_arena DB active.");
            appendLog("[DATABASE] Simulation run logger: ONLINE.");
        } else {
            appendLog("[DATABASE] MySQL connection FAILED - running in offline mode.");
            appendLog("[WARNING] Simulation runs will NOT be persisted.");
        }
        appendLog("[SYSTEM] All systems nominal. Agent Arena is READY.");
        appendLog("─────────────────────────────────────────────────");
        appendLog("[TIP] Use the sidebar to navigate between environments.");

        JScrollPane consoleScroll = new JScrollPane(consoleArea);
        consoleScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        consoleScroll.setBackground(Theme.BG_CONSOLE);
        consoleScroll.getVerticalScrollBar().setBackground(Theme.BG_CONSOLE);

        // Quick start buttons
        JLabel quickLabel = new JLabel("Quick Start");
        quickLabel.setFont(Theme.FONT_HEADING);
        quickLabel.setForeground(Theme.TEXT_PRIMARY);
        quickLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JPanel quickPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        quickPanel.setBackground(Theme.BG_DARK);

        JButton btnPath = Theme.createStyledButton("🔍 Pathfinding", Theme.ACCENT_PRIMARY);
        btnPath.addActionListener(e -> mainFrame.switchToView("pathfinding"));

        JButton btnGame = Theme.createStyledButton("⚔ Adversarial", Theme.ACCENT_DANGER);
        btnGame.addActionListener(e -> mainFrame.switchToView("adversarial"));

        JButton btnCSP = Theme.createStyledButton("🧩 Constraints", Theme.ACCENT_SECONDARY);
        btnCSP.addActionListener(e -> mainFrame.switchToView("constraint"));

        JButton btnAnalytics = Theme.createStyledButton("📊 Analytics", Theme.ACCENT_SUCCESS);
        btnAnalytics.addActionListener(e -> mainFrame.switchToView("analytics"));

        quickPanel.add(btnPath);
        quickPanel.add(btnGame);
        quickPanel.add(btnCSP);
        quickPanel.add(btnAnalytics);

        // Bottom section with quick start
        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBackground(Theme.BG_DARK);
        quickLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        quickPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottomPanel.add(quickLabel);
        bottomPanel.add(quickPanel);

        // Center section with console
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Theme.BG_DARK);
        consoleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(consoleLabel, BorderLayout.NORTH);
        centerPanel.add(consoleScroll, BorderLayout.CENTER);

        // Top panel
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.setBackground(Theme.BG_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        metricsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        topPanel.add(title);
        topPanel.add(metricsPanel);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void appendLog(String msg) {
        consoleArea.append(msg + "\n");
    }

    public void refreshStats() {
        metricsPanel.removeAll();
        DatabaseManager db = DatabaseManager.getInstance();
        int totalSims = db.getTotalSimulations();
        double winRate = db.getWinRate();
        double avgNodes = db.getAvgNodesExpanded();

        metricsPanel.add(Theme.createMetricCard("Total Simulations Run", String.valueOf(totalSims), Theme.ACCENT_INFO));
        metricsPanel.add(Theme.createMetricCard("Agent Win/Solve Rate", String.format("%.1f%%", winRate), Theme.ACCENT_SUCCESS));
        metricsPanel.add(Theme.createMetricCard("Avg Nodes Expanded", String.format("%.0f", avgNodes), Theme.ACCENT_WARNING));
        metricsPanel.revalidate();
        metricsPanel.repaint();
    }
}
