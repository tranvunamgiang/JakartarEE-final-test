package com.example.jspfinal.dao;

import com.example.jspfinal.entity.PlayerIndex;
import com.example.jspfinal.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp PlayerDAO (Data Access Object)
 * Chịu trách nhiệm cho tất cả các tương tác với cơ sở dữ liệu (CRUD).
 */
public class PlayerDAO {

    /**
     * Lấy tất cả thông tin kết hợp từ các bảng để hiển thị ra danh sách.
     */
    public List<PlayerIndex> getAllPlayerIndex() {
        List<PlayerIndex> list = new ArrayList<>();
        String sql = "SELECT pi.id, p.full_name, p.age, i.name as index_name, pi.value " +
                "FROM player_index pi " +
                "JOIN player p ON pi.player_id = p.player_id " +
                "JOIN indexer i ON pi.index_id = i.index_id " +
                "ORDER BY pi.id";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String playerName = rs.getString("full_name");
                int playerAge = rs.getInt("age");
                String indexName = rs.getString("index_name");
                float value = rs.getFloat("value");
                list.add(new PlayerIndex(id, playerName, playerAge, indexName, value));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Lấy thông tin của một bản ghi player_index cụ thể dựa vào ID.
     */
    public PlayerIndex getPlayerIndexById(int id) {
        PlayerIndex playerIndex = null;
        String sql = "SELECT pi.id, p.full_name, p.age, i.name as index_name, pi.value " +
                "FROM player_index pi " +
                "JOIN player p ON pi.player_id = p.player_id " +
                "JOIN indexer i ON pi.index_id = i.index_id " +
                "WHERE pi.id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String playerName = rs.getString("full_name");
                    int playerAge = rs.getInt("age");
                    String indexName = rs.getString("index_name");
                    float value = rs.getFloat("value");
                    playerIndex = new PlayerIndex(id, playerName, playerAge, indexName, value);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return playerIndex;
    }

    /**
     * Thêm một bản ghi chỉ số mới cho một cầu thủ.
     */
    public void addPlayer(String playerName, int age, String indexName, float value) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);
            int playerId = getOrInsertPlayer(conn, playerName, age);
            int indexId = getIndexIdByName(conn, indexName);
            if (indexId == -1) throw new SQLException("Index name không hợp lệ: " + indexName);

            String insertSql = "INSERT INTO player_index (player_id, index_id, value) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, playerId);
                ps.setInt(2, indexId);
                ps.setFloat(3, value);
                ps.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            e.printStackTrace();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    /**
     * Cập nhật thông tin của một bản ghi chỉ số.
     */
    public void updatePlayerIndex(int id, String playerName, int age, String indexName, float value) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            int playerId = getPlayerIdFromIndexId(conn, id);
            if (playerId == -1) throw new SQLException("Không tìm thấy bản ghi player_index với id = " + id);

            String updatePlayerSql = "UPDATE player SET full_name = ?, name = ?, age = ? WHERE player_id = ?";
            try (PreparedStatement psPlayer = conn.prepareStatement(updatePlayerSql)) {
                psPlayer.setString(1, playerName);
                psPlayer.setString(2, playerName);
                psPlayer.setString(3, String.valueOf(age));
                psPlayer.setInt(4, playerId);
                psPlayer.executeUpdate();
            }

            int newIndexId = getIndexIdByName(conn, indexName);
            if (newIndexId == -1) throw new SQLException("Tên chỉ số không hợp lệ: " + indexName);

            String updatePlayerIndexSql = "UPDATE player_index SET index_id = ?, value = ? WHERE id = ?";
            try (PreparedStatement psIndex = conn.prepareStatement(updatePlayerIndexSql)) {
                psIndex.setInt(1, newIndexId);
                psIndex.setFloat(2, value);
                psIndex.setInt(3, id);
                psIndex.executeUpdate();
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            e.printStackTrace();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    /**
     * Xóa một bản ghi chỉ số và dọn dẹp cầu thủ nếu cần.
     */
    public boolean deletePlayerIndexById(int id) throws SQLException {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false); // Bắt đầu transaction

            // Bước 1: Lấy player_id từ id của player_index TRƯỚC KHI xóa
            int playerId = getPlayerIdFromIndexId(conn, id);
            if (playerId == -1) {
                // Không tìm thấy bản ghi để xóa, rollback và báo thất bại
                System.err.println("Không tìm thấy bản ghi với id = " + id + " để xóa.");
                conn.rollback();
                return false;
            }

            // Bước 2: Xóa bản ghi chỉ số khỏi bảng `player_index`
            String deleteIndexSql = "DELETE FROM player_index WHERE id = ?";
            int rowsAffected;
            try (PreparedStatement ps = conn.prepareStatement(deleteIndexSql)) {
                ps.setInt(1, id);
                rowsAffected = ps.executeUpdate();
            }

            // Nếu không có dòng nào bị ảnh hưởng, tức là id không tồn tại
            if (rowsAffected == 0) {
                conn.rollback();
                return false;
            }

            // Bước 3: Đếm xem cầu thủ đó còn bao nhiêu chỉ số khác
            int remainingIndexes = 0;
            String countSql = "SELECT COUNT(*) FROM player_index WHERE player_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(countSql)) {
                ps.setInt(1, playerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        remainingIndexes = rs.getInt(1);
                    }
                }
            }

            // Bước 4: Nếu không còn chỉ số nào, xóa luôn cầu thủ khỏi bảng `player`
            if (remainingIndexes == 0) {
                System.out.println("Cầu thủ không còn chỉ số nào, tiến hành xóa cầu thủ id = " + playerId);
                String deletePlayerSql = "DELETE FROM player WHERE player_id = ?";
                try (PreparedStatement ps = conn.prepareStatement(deletePlayerSql)) {
                    ps.setInt(1, playerId);
                    ps.executeUpdate();
                }
            }

            conn.commit(); // Tất cả thành công, lưu lại thay đổi
            return true; // Báo thành công

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback(); // Nếu có lỗi, hủy bỏ tất cả
            }
            System.err.println("Lỗi SQL khi xóa. Đã rollback transaction.");
            e.printStackTrace();
            throw e; // Ném lỗi ra ngoài để Servlet xử lý
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true); // Trả lại trạng thái mặc định
                conn.close();
            }
        }
    }
    // --- CÁC PHƯƠNG THỨC HỖ TRỢ (PRIVATE) ---

    private int getPlayerIdFromIndexId(Connection conn, int id) throws SQLException {
        String sql = "SELECT player_id FROM player_index WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("player_id");
            }
        }
        return -1;
    }

    private int getOrInsertPlayer(Connection conn, String fullName, int age) throws SQLException {
        String selectSql = "SELECT player_id FROM player WHERE full_name = ?";
        try (PreparedStatement psSelect = conn.prepareStatement(selectSql)) {
            psSelect.setString(1, fullName);
            try (ResultSet rs = psSelect.executeQuery()) {
                if (rs.next()) return rs.getInt("player_id");
            }
        }

        String insertSql = "INSERT INTO player (full_name, name, age) VALUES (?, ?, ?)";
        try (PreparedStatement psInsert = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
            psInsert.setString(1, fullName);
            psInsert.setString(2, fullName);
            psInsert.setString(3, String.valueOf(age));
            psInsert.executeUpdate();
            try (ResultSet generatedKeys = psInsert.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                } else {
                    throw new SQLException("Tạo cầu thủ thất bại, không lấy được ID.");
                }
            }
        }
    }

    private int getIndexIdByName(Connection conn, String name) throws SQLException {
        String sql = "SELECT index_id FROM indexer WHERE name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("index_id");
            }
        }
        return -1;
    }

    public void deletePlayerIndex(int id) {
    }
}