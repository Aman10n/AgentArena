package com.agentarena.ui;

import com.agentarena.db.DatabaseManager;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final CardLayout cardLayout;
    private final JPanel contentPanel;
    private DashboardPanel dashboardPanel;

    public MainFrame() {
        setTitle("Agent Arena - AI Simulation Platform");
        setSize(1200, 800);
        setMinimumSize(new Dimension(1200, 800));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DARK);

        // Initialize database
        DatabaseManager.getInstance();

        // Main layout
        setLayout(new BorderLayout());

        // Card layout for content
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BG_DARK);

        // Create view panels
        dashboardPanel = new DashboardPanel(this);
        PathfindingPanel pathfindingPanel = new PathfindingPanel();
        AdversarialPanel adversarialPanel = new AdversarialPanel();
        ConstraintPanel constraintPanel = new ConstraintPanel();
        AnalyticsPanel analyticsPanel = new AnalyticsPanel();

        // Register cards
        contentPanel.add(dashboardPanel, "dashboard");
        contentPanel.add(pathfindingPanel, "pathfinding");
        contentPanel.add(adversarialPanel, "adversarial");
        contentPanel.add(constraintPanel, "constraint");
        contentPanel.add(analyticsPanel, "analytics");

        // Sidebar
        Sidebar sidebar = new Sidebar(e -> {
            String command = e.getActionCommand();
            cardLayout.show(contentPanel, command);
            if (command.equals("dashboard")) {
                dashboardPanel.refreshStats();
            }
            if (command.equals("analytics")) {
                analyticsPanel.refreshData();
            }
        });

        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Cleanup on close
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                DatabaseManager.getInstance().close();
            }
        });
    }

    public void switchToView(String viewName) {
        cardLayout.show(contentPanel, viewName);
    }
}
