package com.librarymanagement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;

public class IssueReturnPanel extends JPanel {

    private final IssueDAO issueDAO = new IssueDAO();

    private final JTextField bookIdField = new JTextField();
    private final JTextField memberIdField = new JTextField();
    private final JTextField dueDateField = new JTextField();

    private final JTextField issueIdField = new JTextField();

    private final JLabel countLabel = new JLabel("Currently Issued Books: 0");

    private final Color BLUE = new Color(48, 105, 190);
    private final Color DARK = new Color(25, 38, 60);

    public IssueReturnPanel() {

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(243, 246, 251));
        setBorder(new EmptyBorder(30, 30, 30, 30));

        // Heading
        JLabel heading = new JLabel("Book Issue & Return");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 28));
        heading.setForeground(DARK);

        JLabel subtitle = new JLabel(
                "Manage book issue and return records"
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        header.add(heading);
        header.add(Box.createVerticalStrut(8));
        header.add(subtitle);

        // Issue Book Form
        JPanel issueForm = new JPanel(new GridLayout(3, 2, 15, 15));
        issueForm.setBackground(Color.WHITE);
        issueForm.setBorder(new EmptyBorder(25, 25, 25, 25));

        issueForm.add(createField("Book ID", bookIdField));
        issueForm.add(createField("Member ID", memberIdField));
        issueForm.add(createField(
                "Due Date (YYYY-MM-DD)", dueDateField
        ));

        JButton issueButton = createButton("Issue Book");

        JPanel issueButtonPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );
        issueButtonPanel.setOpaque(false);
        issueButtonPanel.add(issueButton);

        // Return Book Form
        JPanel returnForm = new JPanel(new BorderLayout(15, 15));
        returnForm.setBackground(Color.WHITE);
        returnForm.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel returnHeading = new JLabel("Return Book");
        returnHeading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        returnHeading.setForeground(DARK);

        JPanel returnInput = new JPanel(new BorderLayout(12, 12));
        returnInput.setOpaque(false);

        returnInput.add(
                createField("Issue ID", issueIdField),
                BorderLayout.CENTER
        );

        JButton returnButton = createButton("Return Book");
        returnInput.add(returnButton, BorderLayout.EAST);

        returnForm.add(returnHeading, BorderLayout.NORTH);
        returnForm.add(returnInput, BorderLayout.CENTER);

        // Count and Refresh
        JPanel summary = new JPanel(new BorderLayout());
        summary.setBackground(Color.WHITE);
        summary.setBorder(new EmptyBorder(20, 25, 20, 25));

        countLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 17)
        );
        countLabel.setForeground(BLUE);

        JButton refreshButton = createButton("Refresh Count");

        summary.add(countLabel, BorderLayout.CENTER);
        summary.add(refreshButton, BorderLayout.EAST);

        // Center Layout
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        center.add(issueForm);
        center.add(Box.createVerticalStrut(12));
        center.add(issueButtonPanel);
        center.add(Box.createVerticalStrut(25));
        center.add(returnForm);
        center.add(Box.createVerticalStrut(25));
        center.add(summary);

        add(header, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);

        // Button Actions
        issueButton.addActionListener(e -> issueBook());
        returnButton.addActionListener(e -> returnBook());
        refreshButton.addActionListener(e -> refreshCount());

        refreshCount();
    }

    // Create Input Field
    private JPanel createField(String label, JTextField field) {

        JPanel panel = new JPanel(new BorderLayout(5, 7));
        panel.setOpaque(false);

        JLabel name = new JLabel(label);
        name.setFont(new Font("Segoe UI", Font.BOLD, 13));

        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(180, 35));

        panel.add(name, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    // Button Design
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Issue Book
    private void issueBook() {

        try {
            int bookId = Integer.parseInt(
                    bookIdField.getText().trim()
            );

            int memberId = Integer.parseInt(
                    memberIdField.getText().trim()
            );

            LocalDate dueDate = LocalDate.parse(
                    dueDateField.getText().trim()
            );

            boolean issued = issueDAO.issueBook(
                    bookId, memberId, dueDate
            );

            if (issued) {
                showMessage("Book issued successfully!");

                bookIdField.setText("");
                memberIdField.setText("");
                dueDateField.setText("");

                refreshCount();

            } else {
                showMessage(
                        "Book is not available or Book ID is incorrect."
                );
            }

        } catch (NumberFormatException e) {
            showMessage("Please enter valid Book ID and Member ID.");

        } catch (java.time.format.DateTimeParseException e) {
            showMessage("Enter Due Date in YYYY-MM-DD format.");

        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage());

        } catch (SQLException e) {
            showMessage("Database Error: " + e.getMessage());
        }
    }

    // Return Book
    private void returnBook() {

        try {
            int issueId = Integer.parseInt(
                    issueIdField.getText().trim()
            );

            boolean returned = issueDAO.returnBook(issueId);

            if (returned) {
                showMessage("Book returned successfully!");
                issueIdField.setText("");
                refreshCount();

            } else {
                showMessage(
                        "Active issue record not found."
                );
            }

        } catch (NumberFormatException e) {
            showMessage("Please enter a valid Issue ID.");

        } catch (SQLException e) {
            showMessage("Database Error: " + e.getMessage());
        }
    }

    // Refresh Issued Book Count
    private void refreshCount() {

        try {
            int count = issueDAO.getActiveIssueCount();

            countLabel.setText(
                    "Currently Issued Books: " + count
            );

        } catch (SQLException e) {
            countLabel.setText("Issued Books: Unable to load");
            showMessage("Database Error: " + e.getMessage());
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}