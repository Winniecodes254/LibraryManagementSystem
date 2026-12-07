package com.winnie.librarymanagementsystem.view;

import com.winnie.librarymanagementsystem.service.ActivityLogService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ActivityLogs extends JFrame {

    private final Color NAVY = new Color(19, 25, 45);
    private final Color PURPLE = new Color(124, 92, 255);
    private final Color BACKGROUND = new Color(246, 247, 252);

    private final ActivityLogService logService =
            new ActivityLogService();

    private JTable logsTable;
    private JLabel totalLogsLabel;

    public ActivityLogs() {

        setTitle("Library Management System - Activity Logs");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        setLayout(new BorderLayout());

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setPreferredSize(new Dimension(1200, 85));

        JLabel heading = new JLabel("  Administrator Activity Logs");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 25));
        heading.setForeground(Color.WHITE);

        header.add(heading, BorderLayout.WEST);

        // MAIN CONTENT
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(
                25, 30, 25, 30
        ));

        // TOP PANEL
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);

        JLabel description = new JLabel(
                "Monitor activities performed by administrators."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        description.setForeground(NAVY);

        totalLogsLabel = new JLabel("Total Activities: 0");
        totalLogsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        totalLogsLabel.setForeground(PURPLE);

        topPanel.add(description, BorderLayout.WEST);
        topPanel.add(totalLogsLabel, BorderLayout.EAST);

        // TABLE
        logsTable = new JTable();

        logsTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        logsTable.setRowHeight(35);
        logsTable.setSelectionBackground(new Color(225, 218, 255));
        logsTable.setSelectionForeground(NAVY);

        logsTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );

        logsTable.getTableHeader().setBackground(NAVY);
        logsTable.getTableHeader().setForeground(Color.WHITE);
        logsTable.getTableHeader().setPreferredSize(
                new Dimension(0, 40)
        );

        JScrollPane scrollPane = new JScrollPane(logsTable);
        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        // BUTTON PANEL
        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 15, 10)
        );
        buttonPanel.setOpaque(false);

        JButton refreshButton = new JButton("REFRESH");
        refreshButton.setBackground(PURPLE);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );
        refreshButton.setFocusPainted(false);

        JButton backButton = new JButton("BACK TO DASHBOARD");
        backButton.setBackground(NAVY);
        backButton.setForeground(Color.WHITE);
        backButton.setFont(
                new Font("Segoe UI", Font.BOLD, 13)
        );
        backButton.setFocusPainted(false);

        refreshButton.addActionListener(e -> loadLogs());

        backButton.addActionListener(e -> {
            new Dashboard().setVisible(true);
            dispose();
        });

        buttonPanel.add(refreshButton);
        buttonPanel.add(backButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        loadLogs();

    }

    private void loadLogs() {

        DefaultTableModel model = logService.getAllLogs();

        logsTable.setModel(model);

        totalLogsLabel.setText(
                "Total Activities: " + model.getRowCount()
        );
    }
}