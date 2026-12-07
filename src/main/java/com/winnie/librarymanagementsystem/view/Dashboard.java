package com.winnie.librarymanagementsystem.view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import com.winnie.librarymanagementsystem.service.DashboardService;

public class Dashboard extends JFrame {

    private String adminUsername;
    private static String currentAdminUsername;

    private final Color NAVY = new Color(19, 25, 45);
    private final Color PURPLE = new Color(124, 92, 255);
    private final Color BACKGROUND = new Color(246, 247, 252);

    public Dashboard() {
        this(currentAdminUsername);
    }

    public Dashboard(String adminUsername) {

        this.adminUsername = adminUsername;
        setCurrentAdminUsername(adminUsername);

        setTitle("Library Management System");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        setLayout(new BorderLayout());

        // ================= SIDEBAR =================

        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(240, 750));
        sidebar.setBackground(NAVY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("  📚 LIBRARY SYSTEM");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        logo.setBorder(
                BorderFactory.createEmptyBorder(35, 10, 40, 10)
        );

        sidebar.add(logo);

        JLabel menuLabel = new JLabel("  MAIN MENU");
        menuLabel.setForeground(new Color(155, 160, 180));
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menuLabel.setBorder(
                BorderFactory.createEmptyBorder(0, 10, 15, 0)
        );

        sidebar.add(menuLabel);

        String[] menuItems = {
            "Dashboard",
            "Manage Books",
            "Manage Members",
            "Borrow Books",
            "Return Books",
            "Reports",
            "Activity Logs",
            "My Profile",
            "Change Password",
            "Logout"
        };

        for (String item : menuItems) {

            JButton button = new JButton(item);

            button.setMaximumSize(new Dimension(220, 45));
            button.setPreferredSize(new Dimension(220, 45));
            button.setAlignmentX(Component.CENTER_ALIGNMENT);

            button.setBackground(
                    item.equals("Dashboard") ? PURPLE : NAVY
            );

            button.setForeground(Color.WHITE);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            button.setBorder(
                    BorderFactory.createEmptyBorder(0, 20, 0, 10)
            );

            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            if (!item.equals("Dashboard")) {

                button.addMouseListener(new java.awt.event.MouseAdapter() {

                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent e) {
                        button.setBackground(new Color(45, 53, 78));
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent e) {
                        button.setBackground(NAVY);
                    }
                });
            }

            button.addActionListener(e -> navigate(item));

            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(8));
        }

        JLabel footer = new JLabel("Library Management System");
        footer.setForeground(new Color(140, 145, 165));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footer.setBorder(
                BorderFactory.createEmptyBorder(30, 15, 15, 10)
        );

        sidebar.add(Box.createVerticalGlue());
        sidebar.add(footer);

        // ================= MAIN CONTENT =================

        JPanel mainPanel = new JPanel(new BorderLayout(0, 25));
        mainPanel.setBackground(BACKGROUND);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 35, 30, 35)
        );

        // ================= HEADER =================

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
        heading.setForeground(NAVY);

        String displayName = adminUsername == null
                ? "Administrator"
                : adminUsername;

        JLabel welcome = new JLabel(
                "Logged in as: " + displayName + "   "
        );

        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcome.setForeground(new Color(110, 115, 130));

        header.add(heading, BorderLayout.WEST);
        header.add(welcome, BorderLayout.EAST);

        // ================= CENTER CONTENT =================

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(
                new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        // ================= BEAR WELCOME BANNER =================
   
JPanel heroPanel = new JPanel(new BorderLayout()) {

    @Override
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        GradientPaint gradient = new GradientPaint(
                0, 0, new Color(190, 160, 255),
                getWidth(), getHeight(), new Color(255, 205, 230)
        );

        g2.setPaint(gradient);

        g2.fillRoundRect(
                0, 0, getWidth(), getHeight(), 35, 35
        );

        g2.dispose();

        super.paintComponent(g);
    }
};
heroPanel.setOpaque(false);
heroPanel.setMaximumSize(new Dimension(1000, 215));

        heroPanel.setBorder(
                BorderFactory.createEmptyBorder(20, 30, 15, 25)
        );

        JPanel heroText = new JPanel();
        heroText.setOpaque(false);
        heroText.setLayout(
                new BoxLayout(heroText, BoxLayout.Y_AXIS)
        );

        JLabel greeting = new JLabel("Hello, " + displayName + "! 💜");

        greeting.setFont(
                new Font("Segoe UI", Font.BOLD, 25)
        );

        greeting.setForeground(NAVY);

        JLabel message = new JLabel(
                "Welcome back to your library."
        );

        message.setFont(
                new Font("Segoe UI", Font.PLAIN, 16)
        );

        message.setForeground(new Color(85, 85, 110));

        JLabel subtitle = new JLabel(
                "Let's make today a productive reading day!"
        );

        subtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        subtitle.setForeground(new Color(110, 105, 135));

        heroText.add(Box.createVerticalStrut(20));
        heroText.add(greeting);
        heroText.add(Box.createVerticalStrut(12));
        heroText.add(message);
        heroText.add(Box.createVerticalStrut(8));
        heroText.add(subtitle);
 java.net.URL bearURL = getClass().getResource("/images/library-bear.png");

Image bearImage = null;

if (bearURL != null) {
    bearImage = new ImageIcon(bearURL).getImage();
} else {
    System.out.println("Bear image not found!");
}

final Image finalBearImage = bearImage;

final double[] bounce = {0};

JPanel bear = new JPanel() {

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (finalBearImage != null) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            int originalWidth = finalBearImage.getWidth(this);
            int originalHeight = finalBearImage.getHeight(this);

            double scale = Math.min(
                    165.0 / originalWidth,
                    170.0 / originalHeight
            );

            int imageWidth = (int) (originalWidth * scale);
            int imageHeight = (int) (originalHeight * scale);

int movement = 0;
            int x = (getWidth() - imageWidth) / 2;
            int y = (getHeight() - imageHeight) / 2 + movement;

            g2.drawImage(
                    finalBearImage,
                    x, y,
                    imageWidth, imageHeight,
                    this
            );

            g2.dispose();
        }
    }
};

bear.setPreferredSize(new Dimension(180, 190));
bear.setMinimumSize(new Dimension(180, 190));
bear.setOpaque(false);

Timer bearTimer = new Timer(40, e -> {
    bounce[0] += 0.12;
    bear.repaint();
});

bearTimer.start();
        heroPanel.add(heroText, BorderLayout.WEST);
JPanel bearContainer = new JPanel(new BorderLayout());
bearContainer.setOpaque(false);

bearContainer.setBorder(
        BorderFactory.createEmptyBorder(0, 0, 0, 55)
);

bearContainer.add(bear, BorderLayout.CENTER);

heroPanel.add(bearContainer, BorderLayout.EAST);
content.add(heroPanel);
content.add(Box.createVerticalStrut(25));

        // ================= STATISTICS =================

        JLabel statsHeading = new JLabel("Library Overview");

        statsHeading.setFont(
                new Font("Segoe UI", Font.BOLD, 21)
        );

        statsHeading.setForeground(NAVY);

        content.add(statsHeading);
        content.add(Box.createVerticalStrut(18));

DashboardService dashboardService = new DashboardService();

int[] stats = dashboardService.getDashboardStats();
int lowStock = dashboardService.getLowStockCount();
        JPanel statistics = new JPanel(
new GridLayout(1, 5, 12, 0)        );

        statistics.setOpaque(false);
        statistics.setMaximumSize(new Dimension(1000, 145));
        statistics.setPreferredSize(new Dimension(900, 145));

        statistics.add(
                createCard("Total Books", String.valueOf(stats[0]),
                        PURPLE, "BOOK COLLECTION")
        );

        statistics.add(
                createCard("Available Books", String.valueOf(stats[1]),
                        new Color(40, 167, 110), "READY TO BORROW")
        );

        statistics.add(
                createCard("Borrowed Books", String.valueOf(stats[2]),
                        new Color(230, 150, 40), "CURRENTLY BORROWED")
        );

        statistics.add(
                createCard("Registered Members", String.valueOf(stats[3]),
                        new Color(60, 130, 210), "LIBRARY MEMBERS")
        );
        statistics.add(
        createCard("Low Stock Books", String.valueOf(lowStock),
                new Color(220, 65, 65), "2 OR FEWER AVAILABLE")
);

        content.add(statistics);
        // ================= LOW STOCK ALERT =================

String lowStockBooks = dashboardService.getLowStockBooks();

if (!lowStockBooks.isEmpty()) {

    JPanel alertPanel = new JPanel(new BorderLayout(10, 10));

    alertPanel.setBackground(new Color(255, 240, 240));

    alertPanel.setBorder(
            BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                            new Color(230, 100, 100)
                    ),
                    BorderFactory.createEmptyBorder(15, 18, 15, 18)
            )
    );

    JLabel alertTitle = new JLabel("⚠ LOW STOCK ALERT");

    alertTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 16)
    );

    alertTitle.setForeground(new Color(190, 45, 45));

    JTextArea alertDetails = new JTextArea(lowStockBooks);

    alertDetails.setEditable(false);
    alertDetails.setOpaque(false);
    alertDetails.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    alertDetails.setForeground(NAVY);

    alertPanel.add(alertTitle, BorderLayout.NORTH);
    alertPanel.add(alertDetails, BorderLayout.CENTER);

    alertPanel.setMaximumSize(new Dimension(1000, 180));

    content.add(Box.createVerticalStrut(18));
    content.add(alertPanel);
}

        content.add(Box.createVerticalStrut(30));
// ================= RECENT ACTIVITY =================

JLabel recentHeading = new JLabel("Recent Activity");

recentHeading.setFont(
        new Font("Segoe UI", Font.BOLD, 21)
);

recentHeading.setForeground(NAVY);

content.add(recentHeading);
content.add(Box.createVerticalStrut(12));

JTable recentTable = new JTable(
        new com.winnie.librarymanagementsystem.service.ActivityLogService()
                .getRecentActivities()
);
recentTable.getColumnModel().getColumn(1).setCellRenderer(
        new javax.swing.table.DefaultTableCellRenderer() {

    @Override
    public java.awt.Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {

        JLabel label = (JLabel) super.getTableCellRendererComponent(
                table, value, isSelected, hasFocus, row, column
        );

        label.setHorizontalAlignment(JLabel.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));

        String action = value == null ? "" : value.toString();

        if (action.contains("ADD") || action.contains("REGISTER")) {
            label.setForeground(new Color(30, 145, 85));
        } else if (action.contains("BORROW")) {
            label.setForeground(new Color(45, 110, 210));
        } else if (action.contains("RETURN")) {
            label.setForeground(new Color(130, 80, 190));
        } else if (action.contains("DELETE")) {
            label.setForeground(new Color(210, 65, 65));
        } else {
            label.setForeground(new Color(110, 80, 170));
        }

        return label;
    }
});

recentTable.setRowHeight(35);

recentTable.setFont(
        new Font("Segoe UI", Font.PLAIN, 12)
);

recentTable.setForeground(NAVY);

recentTable.setGridColor(new Color(235, 230, 245));

recentTable.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
);

recentTable.getTableHeader().setBackground(
        new Color(235, 230, 255)
);

recentTable.getTableHeader().setForeground(NAVY);

recentTable.setSelectionBackground(
        new Color(225, 210, 255)
);

JScrollPane recentScroll = new JScrollPane(recentTable);

recentScroll.setPreferredSize(new Dimension(950, 190));
recentScroll.setMaximumSize(new Dimension(1000, 190));

recentScroll.setBorder(
        BorderFactory.createLineBorder(
                new Color(230, 220, 245)
        )
);

content.add(recentScroll);
content.add(Box.createVerticalStrut(25));
        // ================= BOTTOM MESSAGE =================

        JPanel bottomPanel = new JPanel(new BorderLayout());

        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.setMaximumSize(new Dimension(1000, 90));

        bottomPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(230, 230, 240)
                        ),
                        BorderFactory.createEmptyBorder(18, 22, 18, 22)
                )
        );

        JLabel bottomTitle = new JLabel(
                "A little reminder 💜"
        );

        bottomTitle.setFont(
                new Font("Segoe UI", Font.BOLD, 15)
        );

        bottomTitle.setForeground(NAVY);

        JLabel bottomMessage = new JLabel(
                "Every great library begins with a love for learning."
        );

        bottomMessage.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        bottomMessage.setForeground(Color.GRAY);

        JPanel bottomText = new JPanel();
        bottomText.setOpaque(false);
        bottomText.setLayout(
                new BoxLayout(bottomText, BoxLayout.Y_AXIS)
        );

        bottomText.add(bottomTitle);
        bottomText.add(Box.createVerticalStrut(7));
        bottomText.add(bottomMessage);

        bottomPanel.add(bottomText, BorderLayout.WEST);

        content.add(bottomPanel);

        // ================= ASSEMBLE =================

        mainPanel.add(header, BorderLayout.NORTH);
JScrollPane contentScroll = new JScrollPane(content);

contentScroll.setBorder(null);
contentScroll.setOpaque(false);
contentScroll.getViewport().setOpaque(false);

contentScroll.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
);

contentScroll.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
);

contentScroll.getVerticalScrollBar().setUnitIncrement(16);

mainPanel.add(contentScroll, BorderLayout.CENTER);
        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);
    }

    // ================= NAVIGATION =================

    private void navigate(String item) {

        switch (item) {

            case "Manage Books":
                new BookManagement().setVisible(true);
                dispose();
                break;

            case "Manage Members":
                new MemberManagement().setVisible(true);
                dispose();
                break;

            case "Borrow Books":
                new BorrowBook().setVisible(true);
                dispose();
                break;

            case "Return Books":
                new ReturnBook().setVisible(true);
                dispose();
                break;

            case "Reports":
                new ReportDashboard().setVisible(true);
                dispose();
                break;

            case "Activity Logs":
                new ActivityLogs().setVisible(true);
                dispose();
                break;

            case "My Profile":
                new AdminProfileForm(adminUsername).setVisible(true);
                dispose();
                break;

            case "Change Password":
                new ChangePasswordForm(adminUsername).setVisible(true);
                dispose();
                break;

            case "Logout":

                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Are you sure you want to logout?",
                        "Confirm Logout",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {
                    new LoginForm().setVisible(true);
                    dispose();
                }

                break;
        }
    }

    // ================= STATISTIC CARD =================

    private JPanel createCard(
            String title,
            String value,
            Color accent,
            String description) {

        JPanel card = new JPanel();

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(Color.WHITE);
        card.addMouseListener(new java.awt.event.MouseAdapter() {

    @Override
    public void mouseEntered(java.awt.event.MouseEvent e) {

        card.setBackground(new Color(245, 239, 255));

        card.setBorder(
                BorderFactory.createLineBorder(
                        new Color(124, 92, 255), 2, true
                )
        );
    }

    @Override
    public void mouseExited(java.awt.event.MouseEvent e) {

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(235, 230, 245), 1, true
                        ),
                        BorderFactory.createEmptyBorder(15, 16, 15, 12)
                )
        );
    }
});
        card.setOpaque(true);
card.setMaximumSize(new Dimension(250, 145));
        card.setBorder(
        BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(235, 230, 245), 1, true
                ),
                BorderFactory.createEmptyBorder(15, 16, 15, 12)
        )
);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 4, 0, 0, accent
                        ),
                        BorderFactory.createEmptyBorder(
                                15, 16, 15, 12
                        )
                )
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 13)
        );

        titleLabel.setForeground(new Color(110, 115, 130));

        JLabel valueLabel = new JLabel(value);

        valueLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 30)
        );

        valueLabel.setForeground(NAVY);

        JLabel descriptionLabel = new JLabel(description);

        descriptionLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 9)
        );

        descriptionLabel.setForeground(accent);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(descriptionLabel);

        return card;
    }

    // ================= ANIMATED TEDDY BEAR =================

  
    // ================= USERNAME =================

    public static void setCurrentAdminUsername(String username) {
        currentAdminUsername = username;
    }

    public static String getCurrentAdminUsername() {
        return currentAdminUsername;
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new Dashboard().setVisible(true);
        });
    }
}