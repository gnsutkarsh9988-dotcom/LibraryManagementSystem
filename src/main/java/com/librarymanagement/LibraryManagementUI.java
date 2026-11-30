package com.librarymanagement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LibraryManagementUI extends JFrame {

    private final Color SIDEBAR = new Color(25, 38, 60);
    private final Color BLUE = new Color(48, 105, 190);
    private final Color BACKGROUND = new Color(243, 246, 251);
    private final Color WHITE = Color.WHITE;

    private CardLayout cardLayout;
    private JPanel mainContent;

    public LibraryManagementUI() {

        setTitle("Library Management System");
        setSize(1100, 700);
        setMinimumSize(new Dimension(850, 550));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BACKGROUND);

        // Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));

        JLabel logo = new JLabel("  LIBRARY");
        logo.setForeground(WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 25));

        JLabel subtitle = new JLabel("  MANAGEMENT SYSTEM");
        subtitle.setForeground(new Color(180, 195, 220));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(45));

        sidebar.add(createNavButton("Dashboard", "DASHBOARD"));
        sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(createNavButton("Books", "BOOKS"));
        sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(createNavButton("Members", "MEMBERS"));
        sidebar.add(Box.createVerticalStrut(12));

        sidebar.add(createNavButton("Issue / Return", "ISSUES"));

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Library System | Java 17");
        footer.setForeground(new Color(180, 195, 220));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        sidebar.add(footer);

        // Main Content
        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        mainContent.setBackground(BACKGROUND);

        mainContent.add(createDashboard(), "DASHBOARD");

        mainContent.add(new BookManagementPanel(), "BOOKS");

mainContent.add(new MemberManagementPanel(), "MEMBERS");

mainContent.add(new IssueReturnPanel(), "ISSUES");

        root.add(sidebar, BorderLayout.WEST);
        root.add(mainContent, BorderLayout.CENTER);

        setContentPane(root);
    }

    // Navigation Buttons
    private JButton createNavButton(String text, String page) {

        JButton button = new JButton("   " + text);

        button.setMaximumSize(new Dimension(200, 45));
        button.setPreferredSize(new Dimension(200, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setBackground(SIDEBAR);
        button.setForeground(WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addActionListener(e ->
                cardLayout.show(mainContent, page)
        );

        return button;
    }

    // Dashboard
    private JPanel createDashboard() {

        JPanel panel = new JPanel(new BorderLayout(20, 25));
        panel.setBackground(BACKGROUND);
        panel.setBorder(new EmptyBorder(35, 35, 35, 35));

        JLabel heading = new JLabel("Dashboard");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 30));
        heading.setForeground(SIDEBAR);

        JLabel welcome = new JLabel(
                "Welcome to Library Management System"
        );
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        welcome.setForeground(Color.GRAY);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(welcome);

        JPanel cards = new JPanel(new GridLayout(1, 3, 20, 20));
        cards.setOpaque(false);

        cards.add(createMetricCard("TOTAL BOOKS", "Books"));
        cards.add(createMetricCard("TOTAL MEMBERS", "Members"));
        cards.add(createMetricCard("ISSUED BOOKS", "Issue / Return"));

        JPanel info = new JPanel(new BorderLayout());
        info.setBackground(WHITE);
        info.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 240)),
                new EmptyBorder(25, 25, 25, 25)
        ));

        JLabel infoTitle = new JLabel("Library Overview");
        infoTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel infoText = new JLabel(
                "<html>Manage your library easily.<br><br>"
                + "Add and search books, manage members, "
                + "issue books and record returns.</html>"
        );

        infoText.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        info.add(infoTitle, BorderLayout.NORTH);
        info.add(infoText, BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout(20, 25));
        center.setOpaque(false);

        center.add(cards, BorderLayout.NORTH);
        center.add(info, BorderLayout.CENTER);

        panel.add(header, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    // Dashboard Cards
    private JPanel createMetricCard(String title, String value) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        card.setBackground(WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 240)),
                new EmptyBorder(25, 15, 25, 15)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titleLabel.setForeground(Color.GRAY);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(BLUE);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(18));
        card.add(valueLabel);

        return card;
    }

    // Temporary Module Screens
    private JPanel createPlaceholder(String title, String message) {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BACKGROUND);

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(WHITE);
        box.setBorder(new EmptyBorder(35, 45, 35, 45));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 25));
        heading.setForeground(SIDEBAR);

        JLabel description = new JLabel(message);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description.setForeground(Color.GRAY);

        box.add(heading);
        box.add(Box.createVerticalStrut(15));
        box.add(description);

        panel.add(box);

        return panel;
    }
}