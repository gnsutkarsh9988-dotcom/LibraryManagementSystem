package com.librarymanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookDAO {

    // Add Book
    public void addBook(Book book) throws SQLException {

        String sql = "INSERT INTO books "
                + "(title, author, isbn, category, publisher, "
                + "total_copies, available_copies) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getCategory());
            ps.setString(5, book.getPublisher());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());

            ps.executeUpdate();
        }
    }

    // View All Books
    public List<Book> getAllBooks() throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM books ORDER BY book_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                books.add(mapBook(rs));
            }
        }

        return books;
    }

    // Update Book
    public boolean updateBook(Book book) throws SQLException {

        String sql = "UPDATE books SET title=?, author=?, "
                + "isbn=?, category=?, publisher=?, "
                + "total_copies=?, available_copies=? "
                + "WHERE book_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getCategory());
            ps.setString(5, book.getPublisher());
            ps.setInt(6, book.getTotalCopies());
            ps.setInt(7, book.getAvailableCopies());
            ps.setInt(8, book.getBookId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete Book
    public boolean deleteBook(int bookId) throws SQLException {

        String sql = "DELETE FROM books WHERE book_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookId);

            return ps.executeUpdate() > 0;
        }
    }

    // Search Book by Title, Author or ISBN
    public List<Book> searchBooks(String keyword)
            throws SQLException {

        List<Book> books = new ArrayList<>();

        String sql = "SELECT * FROM books "
                + "WHERE title LIKE ? "
                + "OR author LIKE ? "
                + "OR isbn LIKE ?";

        String search = "%" + keyword.trim() + "%";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    books.add(mapBook(rs));
                }
            }
        }

        return books;
    }

    // Convert Database Record into Book Object
    private Book mapBook(ResultSet rs) throws SQLException {

        return new Book(
                rs.getInt("book_id"),
                rs.getString("title"),
                rs.getString("author"),
                rs.getString("isbn"),
                rs.getString("category"),
                rs.getString("publisher"),
                rs.getInt("total_copies"),
                rs.getInt("available_copies")
        );
    }
}