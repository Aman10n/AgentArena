package com.agentarena.ui;

import javax.swing.*;
import java.awt.*;

public class Theme {
    // Main backgrounds
    public static final Color BG_DARK = new Color(18, 18, 24);
    public static final Color BG_SIDEBAR = new Color(22, 22, 32);
    public static final Color BG_CARD = new Color(30, 30, 44);
    public static final Color BG_CARD_HOVER = new Color(38, 38, 56);
    public static final Color BG_CONSOLE = new Color(12, 12, 18);

    // Accent colors
    public static final Color ACCENT_PRIMARY = new Color(99, 102, 241);
    public static final Color ACCENT_SECONDARY = new Color(139, 92, 246);
    public static final Color ACCENT_SUCCESS = new Color(34, 197, 94);
    public static final Color ACCENT_DANGER = new Color(239, 68, 68);
    public static final Color ACCENT_WARNING = new Color(245, 158, 11);
    public static final Color ACCENT_INFO = new Color(56, 189, 248);

    // Text
    public static final Color TEXT_PRIMARY = new Color(237, 237, 245);
    public static final Color TEXT_SECONDARY = new Color(148, 148, 168);
    public static final Color TEXT_MUTED = new Color(100, 100, 120);

    // Grid colors
    public static final Color GRID_EMPTY = new Color(42, 42, 58);
    public static final Color GRID_WALL = new Color(55, 55, 70);
    public static final Color GRID_START = new Color(34, 197, 94);
    public static final Color GRID_GOAL = new Color(239, 68, 68);
    public static final Color GRID_EXPLORED     = new Color(56, 189, 248, 210); // BFS – teal (default)
    public static final Color GRID_EXPLORED_BFS = new Color(56, 189, 248, 210); // BFS – teal
    public static final Color GRID_EXPLORED_DFS = new Color(249, 115, 22, 210); // DFS – orange
    public static final Color GRID_EXPLORED_UCS = new Color(168, 85, 247, 210); // UCS – purple
    public static final Color GRID_EXPLORED_AST = new Color(34, 197, 94, 210);  // A*  – green
    public static final Color GRID_PATH = new Color(250, 204, 21);
    public static final Color GRID_BORDER = new Color(50, 50, 65);

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);
    public static final Font FONT_MONO_BOLD = new Font("Consolas", Font.BOLD, 13);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_METRIC = new Font("Segoe UI", Font.BOLD, 32);
    public static final Font FONT_GAME = new Font("Segoe UI", Font.BOLD, 48);

    // Sidebar
    public static final int SIDEBAR_WIDTH = 250;
    public static final int SIDEBAR_BTN_HEIGHT = 48;

    // Borders
    public static final Color BORDER_COLOR = new Color(50, 50, 68);

    public static JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setBackground(bg);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 40));
        return btn;
    }

    public static JPanel createMetricCard(String title, String value, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(0, 8));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accentColor.darker(), 1),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_SMALL);
        titleLabel.setForeground(TEXT_SECONDARY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(FONT_METRIC);
        valueLabel.setForeground(accentColor);
        valueLabel.setName("metricValue");

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }
}
