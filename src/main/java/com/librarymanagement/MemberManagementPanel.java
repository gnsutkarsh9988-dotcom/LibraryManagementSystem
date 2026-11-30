package com.librarymanagement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class MemberManagementPanel extends JPanel {

    private final MemberDAO memberDAO = new MemberDAO();

    private final JTextField nameField = new JTextField();
    private final JTextField emailField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField addressField = new JTextField();
    private final JTextField searchField = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Email", "Phone", "Address"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable memberTable = new JTable(model);

    private final Color BLUE = new Color(48, 105, 190);
    private final Color DARK = new Color(25, 38, 60);

    public MemberManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(243, 246, 251));
        setBorder(new EmptyBorder(22, 25, 22, 25));

        // Heading
        JLabel heading = new JLabel("Members Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(DARK);

        // Member Form
        JPanel form = new JPanel(new GridLayout(2, 2, 12, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(15, 15, 15, 15));

        form.add(createField("Full Name", nameField));
        form.add(createField("Email", emailField));
        form.add(createField("Phone", phoneField));
        form.add(createField("Address", addressField));

        JPanel top = new JPanel(new BorderLayout(10, 15));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);

        // Buttons
        JButton addButton = createButton("Add Member");
        JButton updateButton = createButton("Update");
        JButton deleteButton = createButton("Delete");
        JButton clearButton = createButton("Clear");
        JButton refreshButton = createButton("Refresh");

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 8, 8)
        );
        actions.setOpaque(false);

        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        actions.add(clearButton);
        actions.add(refreshButton);

        // Search
        JButton searchButton = createButton("Search");

        JPanel searchPanel = new JPanel(new BorderLayout(8, 8));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Search Members:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(actions, BorderLayout.NORTH);
        bottom.add(searchPanel, BorderLayout.SOUTH);

        // Table
        memberTable.setRowHeight(30);
        memberTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        memberTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );
        memberTable.getTableHeader().setBackground(DARK);
        memberTable.getTableHeader().setForeground(Color.WHITE);
        memberTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(memberTable);

        // Add Components
        add(top, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // Button Actions
        addButton.addActionListener(e -> addMember());
        updateButton.addActionListener(e -> updateMember());
        deleteButton.addActionListener(e -> deleteMember());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> refreshMembers());
        searchButton.addActionListener(e -> searchMembers());

        searchField.addActionListener(e -> searchMembers());

        // Select Member from Table
        memberTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedMember();
            }
        });

        refreshMembers();
    }

    // Form Field
    private JPanel createField(String label, JTextField field) {

        JPanel panel = new JPanel(new BorderLayout(4, 5));
        panel.setOpaque(false);

        JLabel name = new JLabel(label);
        name.setFont(new Font("Segoe UI", Font.BOLD, 12));

        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        panel.add(name, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);

        return panel;
    }

    // Button Design
    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(BLUE);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    // Add Member
    private void addMember() {

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showMessage("Please enter member name.");
            return;
        }

        try {
            Member member = new Member(
                    0,
                    name,
                    getOptionalEmail(),
                    phoneField.getText().trim(),
                    addressField.getText().trim()
            );

            memberDAO.addMember(member);

            showMessage("Member added successfully!");

            clearFields();
            refreshMembers();

        } catch (SQLException e) {
            showMessage("Database Error: " + e.getMessage());
        }
    }

    // Update Member
    private void updateMember() {

        int row = memberTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a member from the table.");
            return;
        }

        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            showMessage("Member name is required.");
            return;
        }

        try {
            int memberId =
                    ((Number) model.getValueAt(row, 0)).intValue();

            Member member = new Member(
                    memberId,
                    name,
                    getOptionalEmail(),
                    phoneField.getText().trim(),
                    addressField.getText().trim()
            );

            boolean updated = memberDAO.updateMember(member);

            if (updated) {
                showMessage("Member updated successfully!");
            } else {
                showMessage("Member not found.");
            }

            clearFields();
            refreshMembers();

        } catch (SQLException e) {
            showMessage("Database Error: " + e.getMessage());
        }
    }

    // Delete Member
    private void deleteMember() {

        int row = memberTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a member to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this member?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int memberId =
                    ((Number) model.getValueAt(row, 0)).intValue();

            boolean deleted = memberDAO.deleteMember(memberId);

            if (deleted) {
                showMessage("Member deleted successfully!");
            } else {
                showMessage("Member not found.");
            }

            clearFields();
            refreshMembers();

        } catch (SQLException e) {
            showMessage("Unable to delete member: " + e.getMessage());
        }
    }

    // Refresh Members
    private void refreshMembers() {

        try {
            List<Member> members = memberDAO.getAllMembers();
            loadMembers(members);

        } catch (SQLException e) {
            showMessage("Unable to load members: " + e.getMessage());
        }
    }

    // Search Members
    private void searchMembers() {

        String keyword = searchField.getText().trim();

        try {
            if (keyword.isEmpty()) {
                refreshMembers();
            } else {
                List<Member> members =
                        memberDAO.searchMembers(keyword);

                loadMembers(members);
            }

        } catch (SQLException e) {
            showMessage("Search Error: " + e.getMessage());
        }
    }

    // Load Members into Table
    private void loadMembers(List<Member> members) {

        model.setRowCount(0);

        for (Member member : members) {

            model.addRow(new Object[]{
                    member.getMemberId(),
                    member.getFullName(),
                    member.getEmail(),
                    member.getPhone(),
                    member.getAddress()
            });
        }
    }

    // Fill Form from Selected Member
    private void fillFormFromSelectedMember() {

        int row = memberTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        nameField.setText(valueOrEmpty(model.getValueAt(row, 1)));
        emailField.setText(valueOrEmpty(model.getValueAt(row, 2)));
        phoneField.setText(valueOrEmpty(model.getValueAt(row, 3)));
        addressField.setText(valueOrEmpty(model.getValueAt(row, 4)));
    }

    private String valueOrEmpty(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String getOptionalEmail() {
        String email = emailField.getText().trim();
        return email.isEmpty() ? null : email;
    }

    // Clear Form
    private void clearFields() {

        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        addressField.setText("");

        memberTable.clearSelection();
        nameField.requestFocusInWindow();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}