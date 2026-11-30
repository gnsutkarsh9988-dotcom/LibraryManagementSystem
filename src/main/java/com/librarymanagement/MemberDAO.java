package com.librarymanagement;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    // Add Member
    public void addMember(Member member) throws SQLException {

        String sql = "INSERT INTO members "
                + "(full_name, email, phone, address) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, member.getFullName());
            ps.setString(2, member.getEmail());
            ps.setString(3, member.getPhone());
            ps.setString(4, member.getAddress());

            ps.executeUpdate();
        }
    }

    // View All Members
    public List<Member> getAllMembers() throws SQLException {

        List<Member> members = new ArrayList<>();

        String sql = "SELECT * FROM members ORDER BY member_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                members.add(mapMember(rs));
            }
        }

        return members;
    }

    // Update Member
    public boolean updateMember(Member member) throws SQLException {

        String sql = "UPDATE members SET full_name=?, email=?, "
                + "phone=?, address=? WHERE member_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, member.getFullName());
            ps.setString(2, member.getEmail());
            ps.setString(3, member.getPhone());
            ps.setString(4, member.getAddress());
            ps.setInt(5, member.getMemberId());

            return ps.executeUpdate() > 0;
        }
    }

    // Delete Member
    public boolean deleteMember(int memberId) throws SQLException {

        String sql = "DELETE FROM members WHERE member_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, memberId);

            return ps.executeUpdate() > 0;
        }
    }

    // Search Member
    public List<Member> searchMembers(String keyword)
            throws SQLException {

        List<Member> members = new ArrayList<>();

        String sql = "SELECT * FROM members "
                + "WHERE full_name LIKE ? "
                + "OR email LIKE ? "
                + "OR phone LIKE ?";

        String search = "%" + keyword.trim() + "%";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(mapMember(rs));
                }
            }
        }

        return members;
    }

    // Convert Database Record into Member Object
    private Member mapMember(ResultSet rs) throws SQLException {

        return new Member(
                rs.getInt("member_id"),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("address")
        );
    }
}