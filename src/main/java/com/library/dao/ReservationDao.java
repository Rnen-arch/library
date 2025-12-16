package com.library.dao;

import com.library.entity.Reservation;
import com.library.dao.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReservationDao {

    // 获取所有预约记录（管理员用）
    public List<Map<String, Object>> getAllReservations() {
        List<Map<String, Object>> reservations = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            // 修改查询条件，不依赖默认值
            String sql = "SELECT r.id, r.user_id, r.book_id, r.reserve_time, r.status, " +
                    "u.username, b.title as book_title, b.deposit " +
                    "FROM reservation r " +
                    "JOIN user u ON r.user_id = u.id " +
                    "JOIN book b ON r.book_id = b.id " +
                    "WHERE r.status IS NULL OR r.status = '预约中' " + // 兼容没有默认值的情况
                    "ORDER BY r.reserve_time DESC";

            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> reservation = new HashMap<>();
                reservation.put("id", rs.getInt("id"));
                reservation.put("user_id", rs.getInt("user_id"));
                reservation.put("book_id", rs.getInt("book_id"));
                reservation.put("username", rs.getString("username"));
                reservation.put("book_title", rs.getString("book_title"));
                reservation.put("reserve_time", rs.getTimestamp("reserve_time"));

                // 处理可能为null的状态
                String status = rs.getString("status");
                if (status == null) {
                    status = "预约中"; // 如果状态为null，设置为默认值
                }
                reservation.put("status", status);

                reservation.put("deposit", rs.getDouble("deposit"));

                reservations.add(reservation);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return reservations;
    }

    // 获取单个用户的预约记录
    public List<Reservation> getUserReservations(int userId) {
        List<Reservation> reservations = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            // 修改SQL，从book表关联查询title和deposit
            String sql = "SELECT r.*, b.title as book_title, b.deposit " +
                    "FROM reservation r " +
                    "JOIN book b ON r.book_id = b.id " +
                    "WHERE r.user_id = ? AND (r.status IS NULL OR r.status = '预约中') " +
                    "ORDER BY r.reserve_time DESC";

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Reservation reservation = new Reservation();
                reservation.setId(rs.getInt("id"));
                reservation.setUser_id(rs.getInt("user_id"));
                reservation.setBook_id(rs.getInt("book_id"));
                reservation.setReserve_time(rs.getTimestamp("reserve_time"));

                String status = rs.getString("status");
                reservation.setStatus(status != null ? status : "预约中");

                // 设置从book表查询的字段
                reservation.setBookTitle(rs.getString("book_title"));
                reservation.setDeposit(rs.getDouble("deposit"));

                reservations.add(reservation);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return reservations;
    }

    public int getActiveReservationsCount() {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT COUNT(*) as count FROM reservation WHERE status = '预约中' OR status IS NULL";
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            return rs.next() ? rs.getInt("count") : 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    // 获取单个预约记录（用于取消时验证）
    public Reservation getReservationById(int reservationId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Reservation reservation = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT r.*, b.title as book_title, b.deposit " +
                    "FROM reservation r " +
                    "JOIN book b ON r.book_id = b.id " +
                    "WHERE r.id = ?";

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, reservationId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                reservation = new Reservation();
                reservation.setId(rs.getInt("id"));
                reservation.setUser_id(rs.getInt("user_id"));
                reservation.setBook_id(rs.getInt("book_id"));
                reservation.setReserve_time(rs.getTimestamp("reserve_time"));
                reservation.setStatus(rs.getString("status"));
                reservation.setBookTitle(rs.getString("book_title"));
                reservation.setDeposit(rs.getDouble("deposit"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return reservation;
    }

    // 用户取消预约 - 只更新预约状态，不操作书籍表
    public boolean cancelReservation(int reservationId, int userId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();

            // 只更新预约状态，不涉及书籍表
            String sql = "UPDATE reservation SET status = '已取消' WHERE id = ? AND user_id = ? " +
                    "AND (status IS NULL OR status = '预约中')";

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, reservationId);
            pstmt.setInt(2, userId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    // 管理员拒绝预约 - 同样只更新预约状态
    public boolean rejectReservation(int reservationId) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();

            String sql = "UPDATE reservation SET status = '已拒绝' WHERE id = ? " +
                    "AND (status IS NULL OR status = '预约中')";

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, reservationId);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
    }

    // 管理员批准预约 - 这里才需要操作书籍表
    public boolean approveReservation(int reservationId) {
        Connection conn = null;
        PreparedStatement pstmtCheck = null;
        PreparedStatement pstmtUpdateReservation = null;
        PreparedStatement pstmtInsertBorrow = null;
        PreparedStatement pstmtUpdateBook = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 检查预约和书籍库存
            String checkSql = "SELECT r.*, b.available, b.title, b.deposit " +
                    "FROM reservation r " +
                    "JOIN book b ON r.book_id = b.id " +
                    "WHERE r.id = ? AND (r.status IS NULL OR r.status = '预约中') AND b.available > 0";

            pstmtCheck = conn.prepareStatement(checkSql);
            pstmtCheck.setInt(1, reservationId);
            rs = pstmtCheck.executeQuery();

            if (!rs.next()) {
                conn.rollback();
                return false;
            }

            int userId = rs.getInt("user_id");
            int bookId = rs.getInt("book_id");
            double deposit = rs.getDouble("deposit");

            // 2. 更新预约状态
            String updateReservationSql = "UPDATE reservation SET status = '已批准' WHERE id = ?";
            pstmtUpdateReservation = conn.prepareStatement(updateReservationSql);
            pstmtUpdateReservation.setInt(1, reservationId);
            int reservationResult = pstmtUpdateReservation.executeUpdate();

            if (reservationResult <= 0) {
                conn.rollback();
                return false;
            }

            // 3. 插入借阅记录
            String insertBorrowSql = "INSERT INTO borrow (user_id, book_id, borrow_time_time, status, deposit) " +
                    "VALUES (?, ?, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), '借阅中', ?)";
            pstmtInsertBorrow = conn.prepareStatement(insertBorrowSql);
            pstmtInsertBorrow.setInt(1, userId);
            pstmtInsertBorrow.setInt(2, bookId);
            pstmtInsertBorrow.setDouble(3, deposit);
            int borrowResult = pstmtInsertBorrow.executeUpdate();

            if (borrowResult <= 0) {
                conn.rollback();
                return false;
            }

            // 4. 减少书籍库存（只有在批准时才操作库存）
            String updateBookSql = "UPDATE book SET available = available - 1 WHERE id = ?";
            pstmtUpdateBook = conn.prepareStatement(updateBookSql);
            pstmtUpdateBook.setInt(1, bookId);
            int bookResult = pstmtUpdateBook.executeUpdate();

            if (bookResult <= 0) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;

        } catch (SQLException e) {  // 修正后的正确语法
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmtCheck, rs);
            DBUtil.close(null, pstmtUpdateReservation, null);
            DBUtil.close(null, pstmtInsertBorrow, null);
            DBUtil.close(null, pstmtUpdateBook, null);
        }
    }
}