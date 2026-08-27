package com.agentarena.ui;

import com.agentarena.db.DatabaseManager;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AnalyticsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel tableModel;
    private final JTable dataTable;
    private final JLabel lblCount;

    public AnalyticsPanel() {
        setLayout(new BorderLayout(0, 0));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Theme.BG_DARK);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        JLabel title = new JLabel("📊 Agent Analytics");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_PRIMARY);

        lblCount = new JLabel("0 records");
        lblCount.setFont(Theme.FONT_BODY);
        lblCount.setForeground(Theme.TEXT_SECONDARY);

        JButton btnRefresh = Theme.createStyledButton("🔄 Refresh", Theme.ACCENT_PRIMARY);
        btnRefresh.addActionListener(e -> refreshData());

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightHeader.setBackground(Theme.BG_DARK);
        rightHeader.add(lblCount);
        rightHeader.add(btnRefresh);

        headerPanel.add(title, BorderLayout.WEST);
        headerPanel.add(rightHeader, BorderLayout.EAST);

        // Table
        String[] columns = {"ID", "Environment", "Algorithm", "Status", "Nodes Evaluated", "Path Cost", "Time (ms)", "Timestamp"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        dataTable = new JTable(tableModel);
        dataTable.setFont(Theme.FONT_MONO);
        dataTable.setBackground(Theme.BG_CARD);
        dataTable.setForeground(Theme.TEXT_PRIMARY);
        dataTable.setSelectionBackground(Theme.ACCENT_PRIMARY.darker());
        dataTable.setSelectionForeground(Theme.TEXT_PRIMARY);
        dataTable.setGridColor(Theme.BORDER_COLOR);
        dataTable.setRowHeight(32);
        dataTable.setAutoCreateRowSorter(true);
        dataTable.setShowGrid(true);
        dataTable.setIntercellSpacing(new Dimension(1, 1));

        // Header styling
        JTableHeader header = dataTable.getTableHeader();
        header.setFont(Theme.FONT_BUTTON);
        header.setBackground(Theme.BG_SIDEBAR);
        header.setForeground(Theme.TEXT_PRIMARY);
        header.setReorderingAllowed(false);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.ACCENT_PRIMARY));

        // Alternating row colors
        dataTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? Theme.BG_CARD : new Color(35, 35, 50));
                }
                setForeground(Theme.TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

                // Color-code status column
                if (column == 3 && value != null) {
                    String val = value.toString();
                    if (val.contains("Reached") || val.contains("Won") || val.contains("Solved")) {
                        setForeground(Theme.ACCENT_SUCCESS);
                    } else if (val.contains("No") || val.contains("Lost")) {
                        setForeground(Theme.ACCENT_DANGER);
                    } else {
                        setForeground(Theme.ACCENT_WARNING);
                    }
                }
                return this;
            }
        });

        // Column widths
        dataTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        dataTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        dataTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        dataTable.getColumnModel().getColumn(3).setPreferredWidth(100);
        dataTable.getColumnModel().getColumn(4).setPreferredWidth(110);
        dataTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        dataTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        dataTable.getColumnModel().getColumn(7).setPreferredWidth(160);

        JScrollPane scrollPane = new JScrollPane(dataTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(Theme.BORDER_COLOR));
        scrollPane.getViewport().setBackground(Theme.BG_CARD);

        // Empty state
        JPanel emptyState = new JPanel(new GridBagLayout());
        emptyState.setBackground(Theme.BG_DARK);
        JLabel emptyLabel = new JLabel("<html><center>No simulation data yet.<br>Run some agents and come back!</center></html>");
        emptyLabel.setFont(Theme.FONT_BODY);
        emptyLabel.setForeground(Theme.TEXT_MUTED);
        emptyState.add(emptyLabel);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Load data on creation
        refreshData();
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        List<Object[]> runs = DatabaseManager.getInstance().getAllRuns();
        for (Object[] row : runs) {
            tableModel.addRow(row);
        }
        lblCount.setText(runs.size() + " records");
    }
}
