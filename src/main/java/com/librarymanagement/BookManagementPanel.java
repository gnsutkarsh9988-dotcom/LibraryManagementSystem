package com.librarymanagement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class BookManagementPanel extends JPanel {

    private final BookDAO bookDAO = new BookDAO();

    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField isbnField = new JTextField();
    private final JTextField categoryField = new JTextField();
    private final JTextField publisherField = new JTextField();
    private final JTextField copiesField = new JTextField("1");
    private final JTextField searchField = new JTextField();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{
                    "ID", "Title", "Author", "ISBN",
                    "Category", "Publisher", "Total", "Available"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable bookTable = new JTable(model);

    private final Color BLUE = new Color(48, 105, 190);
    private final Color DARK = new Color(25, 38, 60);

    public BookManagementPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(243, 246, 251));
        setBorder(new EmptyBorder(22, 25, 22, 25));

        // Heading
        JLabel heading = new JLabel("Books Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(DARK);

        // Book Form
        JPanel form = new JPanel(new GridLayout(2, 3, 12, 10));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(15, 15, 15, 15));

        form.add(createField("Book Title", titleField));
        form.add(createField("Author", authorField));
        form.add(createField("ISBN", isbnField));
        form.add(createField("Category", categoryField));
        form.add(createField("Publisher", publisherField));
        form.add(createField("Total Copies", copiesField));

        JPanel top = new JPanel(new BorderLayout(10, 15));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);

        // Action Buttons
        JButton addButton = createButton("Add Book");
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
        searchPanel.add(new JLabel("Search Books:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(actions, BorderLayout.NORTH);
        bottom.add(searchPanel, BorderLayout.SOUTH);

        // Table
        bookTable.setRowHeight(30);
        bookTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bookTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );
        bookTable.getTableHeader().setBackground(DARK);
        bookTable.getTableHeader().setForeground(Color.WHITE);
        bookTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(bookTable);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(220, 225, 235)
                )
        );

        add(top, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        // Button Actions
        addButton.addActionListener(e -> addBook());
        updateButton.addActionListener(e -> updateBook());
        deleteButton.addActionListener(e -> deleteBook());
        clearButton.addActionListener(e -> clearFields());
        refreshButton.addActionListener(e -> refreshBooks());
        searchButton.addActionListener(e -> searchBooks());

        searchField.addActionListener(e -> searchBooks());

        // Select a book from table
        bookTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedBook();
            }
        });

        refreshBooks();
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
        button.setPreferredSize(new Dimension(105, 34));

        return button;
    }

    // Add Book
    private void addBook() {

        try {
            int copies = getCopies();

            Book book = new Book(
                    0,
                    titleField.getText().trim(),
                    authorField.getText().trim(),
                    getOptionalIsbn(),
                    categoryField.getText().trim(),
                    publisherField.getText().trim(),
                    copies,
                    copies
            );

            if (book.getTitle().isEmpty()
                    || book.getAuthor().isEmpty()) {
                showMessage("Title and Author are required.");
                return;
            }

            bookDAO.addBook(book);

            showMessage("Book added successfully!");
            clearFields();
            refreshBooks();

        } catch (NumberFormatException e) {
            showMessage("Please enter a valid number of copies.");
        } catch (SQLException e) {
            showMessage("Database Error: " + e.getMessage());
        }
    }

    // Update Book
    private void updateBook() {

        int row = bookTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a book from the table.");
            return;
        }

        try {
            int bookId = ((Number) model.getValueAt(row, 0)).intValue();
            int oldTotal = ((Number) model.getValueAt(row, 6)).intValue();
            int oldAvailable = ((Number) model.getValueAt(row, 7)).intValue();

            int borrowedCopies = oldTotal - oldAvailable;
            int newTotal = getCopies();

            if (newTotal < borrowedCopies) {
                showMessage("Total copies cannot be less than issued copies.");
                return;
            }

            Book book = new Book(
                    bookId,
                    titleField.getText().trim(),
                    authorField.getText().trim(),
                    getOptionalIsbn(),
                    categoryField.getText().trim(),
                    publisherField.getText().trim(),
                    newTotal,
                    newTotal - borrowedCopies
            );

            if (book.getTitle().isEmpty()
                    || book.getAuthor().isEmpty()) {
                showMessage("Title and Author are required.");
                return;
            }

            boolean updated = bookDAO.updateBook(book);

            if (updated) {
                showMessage("Book updated successfully!");
            } else {
                showMessage("Book not found.");
            }

            clearFields();
            refreshBooks();

        } catch (NumberFormatException e) {
            showMessage("Please enter a valid number of copies.");
        } catch (SQLException e) {
            showMessage("Database Error: " + e.getMessage());
        }
    }

    // Delete Book
    private void deleteBook() {

        int row = bookTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a book to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this book?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int bookId = ((Number) model.getValueAt(row, 0)).intValue();

            boolean deleted = bookDAO.deleteBook(bookId);

            if (deleted) {
                showMessage("Book deleted successfully!");
            } else {
                showMessage("Book not found.");
            }

            clearFields();
            refreshBooks();

        } catch (SQLException e) {
            showMessage("Unable to delete book: " + e.getMessage());
        }
    }

    // Refresh Books
    private void refreshBooks() {

        try {
            List<Book> books = bookDAO.getAllBooks();
            loadBooks(books);

        } catch (SQLException e) {
            showMessage("Unable to load books: " + e.getMessage());
        }
    }

    // Search Books
    private void searchBooks() {

        String keyword = searchField.getText().trim();

        try {
            if (keyword.isEmpty()) {
                refreshBooks();
            } else {
                List<Book> books = bookDAO.searchBooks(keyword);
                loadBooks(books);
            }

        } catch (SQLException e) {
            showMessage("Search Error: " + e.getMessage());
        }
    }

    // Load Books into Table
    private void loadBooks(List<Book> books) {

        model.setRowCount(0);

        for (Book book : books) {

            model.addRow(new Object[]{
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getIsbn(),
                    book.getCategory(),
                    book.getPublisher(),
                    book.getTotalCopies(),
                    book.getAvailableCopies()
            });
        }
    }

    // Fill Form from Selected Row
    private void fillFormFromSelectedBook() {

        int row = bookTable.getSelectedRow();

        if (row == -1) {
            return;
        }

        titleField.setText(String.valueOf(model.getValueAt(row, 1)));
        authorField.setText(String.valueOf(model.getValueAt(row, 2)));
        isbnField.setText(valueOrEmpty(model.getValueAt(row, 3)));
        categoryField.setText(valueOrEmpty(model.getValueAt(row, 4)));
        publisherField.setText(valueOrEmpty(model.getValueAt(row, 5)));
        copiesField.setText(String.valueOf(model.getValueAt(row, 6)));
    }

    private String valueOrEmpty(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private String getOptionalIsbn() {
        String isbn = isbnField.getText().trim();
        return isbn.isEmpty() ? null : isbn;
    }

    private int getCopies() {

        int copies = Integer.parseInt(copiesField.getText().trim());

        if (copies < 1) {
            throw new NumberFormatException();
        }

        return copies;
    }

    // Clear Form
    private void clearFields() {

        titleField.setText("");
        authorField.setText("");
        isbnField.setText("");
        categoryField.setText("");
        publisherField.setText("");
        copiesField.setText("1");

        bookTable.clearSelection();
        titleField.requestFocusInWindow();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}