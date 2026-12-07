package com.winnie.librarymanagementsystem.view;

import com.winnie.librarymanagementsystem.service.ReportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class ReportDashboard extends JFrame {

    private final Color NAVY = new Color(19, 25, 45);
    private final Color PURPLE = new Color(124, 92, 255);
    private final Color BACKGROUND = new Color(246, 247, 252);
    private final Color WHITE = Color.WHITE;

    private ReportService reportService;
    private JPanel statisticsPanel;
    private JTable popularBooksTable;

    public ReportDashboard() {

        reportService = new ReportService();

        setTitle("Library Management System - Reports");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Heading
        JLabel heading = new JLabel("Reports & Analytics");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
        heading.setForeground(NAVY);

        JButton refreshButton = createButton("Refresh Reports", PURPLE);
        refreshButton.addActionListener(e -> loadReports());

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND);
headerPanel.add(heading, BorderLayout.WEST);

JPanel headerButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
headerButtons.setOpaque(false);

JButton backButton = createButton("← Back to Dashboard", NAVY);
backButton.addActionListener(e -> {
    new Dashboard().setVisible(true);
    dispose();
});

headerButtons.add(refreshButton);
headerButtons.add(backButton);

headerPanel.add(headerButtons, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Statistics cards
        statisticsPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        statisticsPanel.setBackground(BACKGROUND);

        JPanel statisticsContainer = new JPanel(new BorderLayout(10, 10));
        statisticsContainer.setBackground(BACKGROUND);

        JLabel statisticsTitle = new JLabel("Library Overview");
        statisticsTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        statisticsTitle.setForeground(NAVY);

        statisticsContainer.add(statisticsTitle, BorderLayout.NORTH);
        statisticsContainer.add(statisticsPanel, BorderLayout.CENTER);

        // Most borrowed books table
        JLabel popularTitle = new JLabel("Most Borrowed Books");
        popularTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        popularTitle.setForeground(NAVY);

        popularBooksTable = new JTable();
        popularBooksTable.setRowHeight(38);
        popularBooksTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        popularBooksTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 13));
        popularBooksTable.getTableHeader().setBackground(NAVY);
        popularBooksTable.getTableHeader().setForeground(WHITE);

        JScrollPane scrollPane = new JScrollPane(popularBooksTable);

        JPanel popularPanel = new JPanel(new BorderLayout(10, 10));
        popularPanel.setBackground(BACKGROUND);
        popularPanel.add(popularTitle, BorderLayout.NORTH);
        popularPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(20, 20));
        content.setBackground(BACKGROUND);

        content.add(statisticsContainer, BorderLayout.NORTH);
        content.add(popularPanel, BorderLayout.CENTER);

        mainPanel.add(content, BorderLayout.CENTER);

        add(mainPanel);

        loadReports();
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Create a statistics card
    private JPanel createCard(String title, int value, Color accent) {

        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 240)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(100, 105, 120));

        JLabel valueLabel = new JLabel(String.valueOf(value));
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLabel.setForeground(accent);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    // Load all reports
    private void loadReports() {

        statisticsPanel.removeAll();

        Map<String, Integer> statistics =
                reportService.getLibraryStatistics();

        statisticsPanel.add(createCard(
                "Total Books",
                statistics.getOrDefault("Total Books", 0),
                PURPLE
        ));

        statisticsPanel.add(createCard(
                "Registered Members",
                statistics.getOrDefault("Registered Members", 0),
                new Color(30, 140, 190)
        ));

        statisticsPanel.add(createCard(
                "Borrowed Books",
                statistics.getOrDefault("Borrowed Books", 0),
                new Color(230, 150, 40)
        ));

        statisticsPanel.add(createCard(
                "Returned Books",
                statistics.getOrDefault("Returned Books", 0),
                new Color(40, 160, 100)
        ));

        statisticsPanel.add(createCard(
                "Overdue Books",
                statistics.getOrDefault("Overdue Books", 0),
                new Color(200, 60, 60)
        ));

        statisticsPanel.revalidate();
        statisticsPanel.repaint();

        DefaultTableModel model =
                reportService.getMostBorrowedBooks();

        popularBooksTable.setModel(model);
    }
}