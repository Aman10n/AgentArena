package com.agentarena.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Sidebar extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JPanel navButtonsPanel;
    private JButton activeButton;

    public Sidebar(ActionListener navListener) {
        setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));
        setBackground(Theme.BG_SIDEBAR);
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER_COLOR));

        // Header
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Theme.BG_SIDEBAR);
        header.setBorder(BorderFactory.createEmptyBorder(28, 20, 20, 20));

        JLabel appName = new JLabel("⚡ Agent Arena");
        appName.setFont(Theme.FONT_TITLE);
        appName.setForeground(Theme.ACCENT_PRIMARY);
        appName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel greeting = new JLabel("Interactive AI Laboratory");
        greeting.setFont(Theme.FONT_SUBTITLE);
        greeting.setForeground(Theme.TEXT_SECONDARY);
        greeting.setAlignmentX(Component.LEFT_ALIGNMENT);
        greeting.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        header.add(appName);
        header.add(greeting);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER_COLOR);
        sep.setBackground(Theme.BORDER_COLOR);

        JPanel headerWrapper = new JPanel(new BorderLayout());
        headerWrapper.setBackground(Theme.BG_SIDEBAR);
        headerWrapper.add(header, BorderLayout.CENTER);
        headerWrapper.add(sep, BorderLayout.SOUTH);

        // Navigation buttons
        navButtonsPanel = new JPanel();
        navButtonsPanel.setLayout(new BoxLayout(navButtonsPanel, BoxLayout.Y_AXIS));
        navButtonsPanel.setBackground(Theme.BG_SIDEBAR);
        navButtonsPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        String[][] navItems = {
            {"🏠  Dashboard", "dashboard"},
            {"🔍  Pathfinding Engine", "pathfinding"},
            {"⚔  Adversarial Arena", "adversarial"},
            {"🧩  Constraint Chamber", "constraint"},
            {"📊  Agent Analytics", "analytics"}
        };

        for (String[] item : navItems) {
            JButton btn = createNavButton(item[0], item[1], navListener);
            navButtonsPanel.add(btn);
            navButtonsPanel.add(Box.createVerticalStrut(4));
        }

        // Version label at bottom
        JLabel version = new JLabel("v1.0.0 - AI Engine Ready");
        version.setFont(Theme.FONT_SMALL);
        version.setForeground(Theme.TEXT_MUTED);
        version.setHorizontalAlignment(SwingConstants.CENTER);
        version.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        add(headerWrapper, BorderLayout.NORTH);
        add(navButtonsPanel, BorderLayout.CENTER);
        add(version, BorderLayout.SOUTH);

        // Set first button as active
        if (navButtonsPanel.getComponentCount() > 0) {
            activeButton = (JButton) navButtonsPanel.getComponent(0);
            activeButton.setBackground(Theme.ACCENT_PRIMARY);
            activeButton.setForeground(Theme.TEXT_PRIMARY);
        }
    }

    private JButton createNavButton(String text, String command, ActionListener listener) {
        JButton btn = new JButton(text);
        btn.setActionCommand(command);
        btn.setFont(Theme.FONT_BODY);
        btn.setForeground(Theme.TEXT_SECONDARY);
        btn.setBackground(Theme.BG_SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, Theme.SIDEBAR_BTN_HEIGHT));
        btn.setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH - 24, Theme.SIDEBAR_BTN_HEIGHT));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != activeButton) {
                    btn.setBackground(Theme.BG_CARD_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != activeButton) {
                    btn.setBackground(Theme.BG_SIDEBAR);
                }
            }
        });

        btn.addActionListener(e -> {
            if (activeButton != null) {
                activeButton.setBackground(Theme.BG_SIDEBAR);
                activeButton.setForeground(Theme.TEXT_SECONDARY);
            }
            activeButton = btn;
            btn.setBackground(Theme.ACCENT_PRIMARY);
            btn.setForeground(Theme.TEXT_PRIMARY);
            listener.actionPerformed(e);
        });

        return btn;
    }
}
