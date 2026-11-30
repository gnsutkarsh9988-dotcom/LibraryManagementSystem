package com.librarymanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class IssueDAO {

    // Issue a Book
    public boolean issueBook(int bookId, int memberId,
                             LocalDate dueDate) throws SQLException {

        if (dueDate == null || dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Due date cannot be in the past."
            );
        }

        String checkSql =
                "SELECT available_copies FROM books "
                + "WHERE book_id = ? FOR UPDATE";

        String updateBookSql =
                "UPDATE books SET available_copies = "
                + "available_copies - 1 "
                + "WHERE book_id = ? AND available_copies > 0";

        String insertIssueSql =
                "INSERT INTO book_issues "
                + "(book_id, member_id, issue_date, due_date, status) "
                + "VALUES (?, ?, CURRENT_DATE, ?, 'ISSUED')";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                // Check book availability
                try (PreparedStatement ps =
                             con.prepareStatement(checkSql)) {

                    ps.setInt(1, bookId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || rs.getInt("available_copies") <= 0) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Reduce available copies
                try (PreparedStatement ps =
                             con.prepareStatement(updateBookSql)) {

                    ps.setInt(1, bookId);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                // Insert issue record
                try (PreparedStatement ps =
                             con.prepareStatement(insertIssueSql)) {

                    ps.setInt(1, bookId);
                    ps.setInt(2, memberId);
                    ps.setDate(3,
                            java.sql.Date.valueOf(dueDate));

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Return a Book
    public boolean returnBook(int issueId) throws SQLException {

        String checkSql =
                "SELECT book_id FROM book_issues "
                + "WHERE issue_id = ? AND status = 'ISSUED' "
                + "FOR UPDATE";

        String updateIssueSql =
                "UPDATE book_issues SET "
                + "status = 'RETURNED', return_date = CURRENT_DATE "
                + "WHERE issue_id = ? AND status = 'ISSUED'";

        String updateBookSql =
                "UPDATE books SET available_copies = "
                + "LEAST(available_copies + 1, total_copies) "
                + "WHERE book_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int bookId;

                // Find active issue
                try (PreparedStatement ps =
                             con.prepareStatement(checkSql)) {

                    ps.setInt(1, issueId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        bookId = rs.getInt("book_id");
                    }
                }

                // Mark book as returned
                try (PreparedStatement ps =
                             con.prepareStatement(updateIssueSql)) {

                    ps.setInt(1, issueId);

                    if (ps.executeUpdate() == 0) {
                        con.rollback();
                        return false;
                    }
                }

                // Increase available copies
                try (PreparedStatement ps =
                             con.prepareStatement(updateBookSql)) {

                    ps.setInt(1, bookId);
                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // Count Currently Issued Books
    public int getActiveIssueCount() throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM book_issues "
                + "WHERE status = 'ISSUED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt(1);
            }
        }

        return 0;
    }
}