package com.library.dao;

import com.library.entity.Borrow;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.*;
import java.util.*;

public class BorrowDao {

    // ============ 1. 基础查询方法 ============

    /**
     * 根据ID查询借阅记录，包含图书信息
     */
    public Borrow findBorrowById(int borrowId) {
        String sql = "SELECT b.*, bk.title, bk.deposit FROM borrow b " +
                "JOIN book bk ON b.book_id = bk.id WHERE b.id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, borrowId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Borrow borrow = new Borrow();
                borrow.setId(rs.getInt("id"));
                borrow.setUserId(rs.getInt("user_id"));
                borrow.setBookId(rs.getInt("book_id"));
                borrow.setBookTitle(rs.getString("title"));
                borrow.setDeposit(rs.getDouble("deposit"));  // 从book表获取
                borrow.setBorrowTime(rs.getTimestamp("borrow_time"));
                borrow.setDueTime(rs.getTimestamp("due_time"));
                borrow.setReturnTime(rs.getTimestamp("return_time"));
                borrow.setStatus(rs.getString("status"));
                borrow.setRenewCount(rs.getInt("renew_count"));
                borrow.setRenewTime(rs.getTimestamp("renew_time"));
                return borrow;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 查询用户的借阅记录
     */
    public List<Borrow> getUserBorrows(int userId) {
        List<Borrow> list = new ArrayList<>();

        String sql = "SELECT b.*, book.title as book_title, book.deposit " +
                "FROM borrow b " +
                "INNER JOIN book ON b.book_id = book.id " +  // 必须JOIN book表
                "WHERE b.user_id = ? " +
                "ORDER BY b.borrow_time DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Borrow borrow = new Borrow();
                borrow.setId(rs.getInt("id"));
                borrow.setUserId(rs.getInt("user_id"));
                borrow.setBookId(rs.getInt("book_id"));

                borrow.setBookTitle(rs.getString("book_title"));

                borrow.setDeposit(rs.getDouble("deposit"));
                borrow.setBorrowTime(rs.getTimestamp("borrow_time"));
                borrow.setDueTime(rs.getTimestamp("due_time"));
                borrow.setReturnTime(rs.getTimestamp("return_time"));
                borrow.setStatus(rs.getString("status"));
                borrow.setRenewCount(rs.getInt("renew_count"));
                borrow.setRenewTime(rs.getTimestamp("renew_time"));

                list.add(borrow);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    // ============ 2. 借阅功能 ============

    /**
     * 借阅图书
     * @param userId 用户ID
     * @param bookId 图书ID
     * @param deposit 押金（从book表获取）
     */
    public boolean borrowBook(int userId, int bookId, double deposit) {
        Connection conn = null;
        PreparedStatement pstmt1 = null;
        PreparedStatement pstmt2 = null;

        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 插入借阅记录
            String sql1 = "INSERT INTO borrow (user_id, book_id, borrow_time, due_time, status) " +
                    "VALUES (?, ?, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), '借阅中')";
            pstmt1 = conn.prepareStatement(sql1);
            pstmt1.setInt(1, userId);
            pstmt1.setInt(2, bookId);

            // 2. 更新图书库存
            String sql2 = "UPDATE book SET available = available - 1 WHERE id = ? AND available > 0";
            pstmt2 = conn.prepareStatement(sql2);
            pstmt2.setInt(1, bookId);

            boolean success1 = pstmt1.executeUpdate() > 0;
            boolean success2 = pstmt2.executeUpdate() > 0;

            if (success1 && success2) {
                // 3. 更新用户借阅统计
                UserDao userDao = new UserDao();
                userDao.updateTotalBorrows(userId);      // 总借阅数+1
                userDao.updateCurrentBorrows(userId, 1); // 当前在借+1

                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt1, null);
            DBUtil.close(null, pstmt2, null);
        }
    }

    // ============ 3. 续借功能 ============

    /**
     * 续借图书
     */
    public boolean renewBook(int borrowId) {
        Connection conn = null;
        PreparedStatement pstmt1 = null;
        PreparedStatement pstmt2 = null;

        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 获取借阅信息
            Borrow borrow = findBorrowById(borrowId);
            if (borrow == null || !"借阅中".equals(borrow.getStatus())) {
                return false;
            }

            // 2. 更新借阅记录
            String sql1 = "UPDATE borrow SET due_time = DATE_ADD(due_time, INTERVAL 30 DAY), " +
                    "renew_count = renew_count + 1, renew_time = NOW() WHERE id = ? AND status = '借阅中' ";
            pstmt1 = conn.prepareStatement(sql1);
            pstmt1.setInt(1, borrowId);

            // 3. 记录续借费
            String sql2 = "INSERT INTO finance (user_id, type, amount) VALUES (?, '续借费', ?)";
            pstmt2 = conn.prepareStatement(sql2);
            pstmt2.setInt(1, borrow.getUserId());
            pstmt2.setDouble(2, -3.0);

            boolean success1 = pstmt1.executeUpdate() > 0;
            boolean success2 = pstmt2.executeUpdate() > 0;

            if (success1 && success2) {
                // 4. 更新用户续借统计
                UserDao userDao = new UserDao();
                userDao.updateTotalRenews(borrow.getUserId());

                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt1, null);
            DBUtil.close(null, pstmt2, null);
        }
    }

    // ============ 4. 归还功能 ============

    /**
     * 归还图书
     */
    public boolean returnBook(int borrowId, double overdueFee) {
        Connection conn = null;
        PreparedStatement pstmt1 = null;
        PreparedStatement pstmt2 = null;
        PreparedStatement pstmt3 = null;

        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 获取借阅信息
            Borrow borrow = findBorrowById(borrowId);
            if (borrow == null || !"借阅中".equals(borrow.getStatus())) {
                return false;
            }

            // 2. 更新借阅记录
            String sql1 = "UPDATE borrow SET return_time = NOW(), status = '已归还' WHERE id = ?";
            pstmt1 = conn.prepareStatement(sql1);
            pstmt1.setInt(1, borrowId);

            // 3. 记录押金退还
            String sql2 = "INSERT INTO finance (user_id, type, amount) VALUES (?, '押金退还', ?)";
            pstmt2 = conn.prepareStatement(sql2);
            pstmt2.setInt(1, borrow.getUserId());
            pstmt2.setDouble(2, borrow.getDeposit());

            // 4. 更新图书库存
            String sql3 = "UPDATE book SET available = available + 1 WHERE id = ?";
            pstmt3 = conn.prepareStatement(sql3);
            pstmt3.setInt(1, borrow.getBookId());

            boolean success1 = pstmt1.executeUpdate() > 0;
            boolean success2 = pstmt2.executeUpdate() > 0;
            boolean success3 = pstmt3.executeUpdate() > 0;

            // 5. 如果有逾期费，记录
            if (overdueFee > 0) {
                String sql4 = "INSERT INTO finance (user_id, type, amount) VALUES (?, '逾期费', ?)";
                try (PreparedStatement pstmt4 = conn.prepareStatement(sql4)) {
                    pstmt4.setInt(1, borrow.getUserId());
                    pstmt4.setDouble(2, -overdueFee);
                    pstmt4.executeUpdate();
                }
            }

            if (success1 && success2 && success3) {
                // 6. 更新用户当前在借数量
                UserDao userDao = new UserDao();
                userDao.updateCurrentBorrows(borrow.getUserId(), -1);

                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt1, null);
            DBUtil.close(null, pstmt2, null);
            DBUtil.close(null, pstmt3, null);
        }
    }

    // ============ 5. 丢失处理 ============

    /**
     * 报告图书丢失
     */
    public boolean reportLost(int borrowId) {
        Connection conn = null;
        PreparedStatement pstmt1 = null;
        PreparedStatement pstmt2 = null;

        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            // 1. 获取借阅信息
            Borrow borrow = findBorrowById(borrowId);
            if (borrow == null || !"借阅中".equals(borrow.getStatus())) {
                return false;
            }

            double compensation = borrow.getDeposit() * 5;  // 5倍押金赔偿

            // 2. 更新借阅记录
            String sql1 = "UPDATE borrow SET return_time = NOW(), status = '已丢失' WHERE id = ?";
            pstmt1 = conn.prepareStatement(sql1);
            pstmt1.setInt(1, borrowId);

            // 3. 记录丢失赔偿
            String sql2 = "INSERT INTO finance (user_id, type, amount) VALUES (?, '丢失赔偿', ?)";
            pstmt2 = conn.prepareStatement(sql2);
            pstmt2.setInt(1, borrow.getUserId());
            pstmt2.setDouble(2, -compensation);

            boolean success1 = pstmt1.executeUpdate() > 0;
            boolean success2 = pstmt2.executeUpdate() > 0;

            if (success1 && success2) {
                conn.commit();
                return true;
            } else {
                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt1, null);
            DBUtil.close(null, pstmt2, null);
        }
    }

    // ============ 6. 预约功能 ============

    /**
     * 预约图书
     */
    public boolean reserveBook(int userId, int bookId) {
        String sql = "INSERT INTO reservation (user_id, book_id, reserve_time, status) " +
                "VALUES (?, ?, NOW(), '预约中')";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setInt(2, bookId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    // ============ 7. 财务相关 ============

    /**
     * 获取用户余额
     */
    public double getUserBalance(int userId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) as balance FROM finance WHERE user_id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("balance");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * 查询用户财务记录
     */
    public List<Map<String, Object>> getFinanceRecords(int userId) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT * FROM finance WHERE user_id = ? ORDER BY create_time DESC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> record = new HashMap<>();
                record.put("id", rs.getInt("id"));
                record.put("type", rs.getString("type"));
                record.put("amount", rs.getDouble("amount"));
                record.put("createTime", rs.getTimestamp("create_time"));
                list.add(record);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * 检查用户是否有足够的余额
     */
    public boolean hasSufficientBalance(int userId, double requiredAmount) {
        double balance = getUserBalance(userId);
        return balance >= requiredAmount;
    }

    // ============ 8. 统计方法 ============

    /**
     * 获取用户逾期记录
     */
    public List<Borrow> getOverdueBorrows(int userId) {
        List<Borrow> list = new ArrayList<>();
        String sql = "SELECT b.*, bk.title, bk.deposit FROM borrow b " +
                "JOIN book bk ON b.book_id = bk.id " +
                "WHERE b.user_id = ? AND b.status = '借阅中' " +
                "AND b.due_time < NOW() ORDER BY b.due_time";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Borrow borrow = new Borrow();
                borrow.setId(rs.getInt("id"));
                borrow.setUserId(rs.getInt("user_id"));
                borrow.setBookId(rs.getInt("book_id"));
                borrow.setBookTitle(rs.getString("title"));
                borrow.setDeposit(rs.getDouble("deposit"));
                borrow.setBorrowTime(rs.getTimestamp("borrow_time"));
                borrow.setDueTime(rs.getTimestamp("due_time"));
                borrow.setReturnTime(rs.getTimestamp("return_time"));
                borrow.setStatus(rs.getString("status"));
                borrow.setRenewCount(rs.getInt("renew_count"));
                borrow.setRenewTime(rs.getTimestamp("renew_time"));
                list.add(borrow);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // 充值
    public boolean addFinance(int userId, String type, double amount) {
        String sql = "INSERT INTO finance (user_id, type, amount) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, type);
            pstmt.setDouble(3, amount);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Borrow> getAllBorrows() {
        List<Borrow> list = new ArrayList<>();
        String sql = "SELECT b.id, b.user_id, b.book_id, b.borrow_time, b.due_time, " +
                "b.return_time, b.status, b.renew_count, b.renew_time, " +
                "u.username, bk.title as book_title " +  // 注意别名
                "FROM borrow b " +
                "JOIN user u ON b.user_id = u.id " +
                "JOIN book bk ON b.book_id = bk.id " +
                "ORDER BY b.borrow_time DESC";

        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Borrow borrow = new Borrow();
                borrow.setId(rs.getInt("id"));
                borrow.setUserId(rs.getInt("user_id"));
                borrow.setBookId(rs.getInt("book_id"));
                borrow.setBookTitle(rs.getString("book_title"));  // 从别名获取
                borrow.setUserName(rs.getString("username"));
                borrow.setBorrowTime(rs.getTimestamp("borrow_time"));  // 确保有这行
                borrow.setDueTime(rs.getTimestamp("due_time"));
                borrow.setReturnTime(rs.getTimestamp("return_time"));
                borrow.setStatus(rs.getString("status"));
                borrow.setRenewCount(rs.getInt("renew_count"));

                list.add(borrow);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return list;
    }

    public int getTotalActiveBorrows() {
        String sql = "SELECT COUNT(*) as count FROM borrow WHERE status = '借阅中'";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 添加调试信息检查时间
    public int getTodayBorrows() {
        String sql = "SELECT COUNT(*) as count FROM borrow WHERE DATE(borrow_time) = CURDATE()";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            System.out.println("=== 查询今日借阅 ===");
            System.out.println("SQL: " + sql);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt("count");
                System.out.println("今日借阅数量: " + count);
                return count;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 统计逾期借阅数量
    public int getOverdueCount() {
        String sql = "SELECT COUNT(*) as count FROM borrow WHERE status = '借阅中' AND due_time < NOW()";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // 查询所有逾期借阅记录
    public List<Borrow> getOverdueBorrows() {
        List<Borrow> borrows = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT b.*, u.username, bk.title as book_title " +
                    "FROM borrow b " +
                    "JOIN user u ON b.user_id = u.id " +
                    "JOIN book bk ON b.book_id = bk.id " +
                    "WHERE b.status = '借阅中' AND b.due_time < NOW() " +
                    "ORDER BY b.borrow_time DESC";

            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Borrow borrow = new Borrow();
                borrow.setId(rs.getInt("id"));
                borrow.setUserId(rs.getInt("user_id"));
                borrow.setUserName(rs.getString("username"));
                borrow.setBookId(rs.getInt("book_id"));
                borrow.setBookTitle(rs.getString("book_title"));
                borrow.setStatus(rs.getString("status"));
                borrow.setBorrowTime(rs.getTimestamp("borrow_time"));
                borrow.setDueTime(rs.getTimestamp("due_time"));
                borrow.setReturnTime(rs.getTimestamp("return_time"));
                borrow.setRenewCount(rs.getInt("renew_count"));
                borrow.setDeposit(rs.getDouble("deposit"));

                borrows.add(borrow);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return borrows;
    }

    public double getTotalIncome() {
        String sql = "SELECT COALESCE(SUM(CASE WHEN type IN ('续借费', '逾期费', '丢失赔偿') THEN amount ELSE 0 END), 0) as income FROM finance";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Math.abs(rs.getDouble("income"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public List<Map<String, Object>> getRecentActivities(int limit) {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT u.username, f.type as action, f.create_time as time " +
                "FROM finance f JOIN user u ON f.user_id = u.id " +
                "UNION " +
                "SELECT u.username, CONCAT('借阅:', b.status) as action, b.borrow_time as time " +
                "FROM borrow b JOIN user u ON b.user_id = u.id " +
                "ORDER BY time DESC LIMIT ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Map<String, Object> activity = new HashMap<>();
                activity.put("username", rs.getString("username"));
                activity.put("action", rs.getString("action"));
                activity.put("time", rs.getTimestamp("time"));
                list.add(activity);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
    // 获取最近借阅记录的方法
    public List<Borrow> getRecentBorrows(int limit) {
        List<Borrow> borrows = new ArrayList<>();
        String sql = "SELECT * FROM borrow ORDER BY borrow_time DESC LIMIT ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Borrow borrow = new Borrow();
                // 设置borrow对象的各个属性
                borrows.add(borrow);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return borrows;
    }


    // 获取总续借次数
    public int getTotalRenews() {
        String sql = "SELECT COALESCE(SUM(renew_count), 0) as total_renews FROM borrow";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("total_renews");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }


    // 强制归还
    public boolean forceReturn(int borrowId) {
        String sql = "UPDATE borrow SET status = '已归还', return_time = NOW() WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, borrowId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateBorrowStatus(int borrowId, String status) {
        String sql = "UPDATE borrow SET status = ?, update_time = NOW() WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, borrowId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteBorrow(int borrowId) {
        String sql = "DELETE FROM borrow WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, borrowId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Borrow> getBorrowsByUserId(int userId) {
        List<Borrow> borrows = new ArrayList<>();
        String sql = "SELECT b.*, u.username as userName, bk.title as bookTitle " +
                "FROM borrow b " +
                "JOIN user u ON b.userId = u.id " +
                "JOIN book bk ON b.bookId = bk.id " +
                "WHERE b.userId = ? ORDER BY b.borrowTime DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Borrow borrow = new Borrow();
                borrow.setId(rs.getInt("id"));
                borrow.setUserId(rs.getInt("userId"));
                borrow.setBookId(rs.getInt("bookId"));
                borrow.setBookTitle(rs.getString("bookTitle"));
                borrow.setDeposit(rs.getDouble("deposit"));
                borrow.setBorrowTime(rs.getDate("borrowTime"));
                borrow.setDueTime(rs.getDate("dueTime"));
                borrow.setReturnTime(rs.getDate("returnTime"));
                borrow.setStatus(rs.getString("status"));
                borrow.setRenewCount(rs.getInt("renewCount"));
                borrow.setRenewTime(rs.getDate("renewTime"));
                borrow.setUserName(rs.getString("userName"));
                borrows.add(borrow);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return borrows;
    }

    public List<Borrow> getActiveBorrows() {
        List<Borrow> borrows = new ArrayList<>();
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            System.out.println("=== 开始查询在借中的记录 ===");

            conn = DBUtil.getConnection();
            System.out.println("数据库连接成功");

            // 修改SQL，从book表获取deposit字段
            String sql = "SELECT b.*, u.username, bk.title as book_title, bk.deposit as book_deposit " +
                    "FROM borrow b " +
                    "JOIN user u ON b.user_id = u.id " +
                    "JOIN book bk ON b.book_id = bk.id " +
                    "WHERE b.status = '借阅中' " +
                    "ORDER BY b.borrow_time DESC";

            System.out.println("执行SQL: " + sql);

            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println("=== 第 " + count + " 条记录 ===");
                System.out.println("ID: " + rs.getInt("id"));
                System.out.println("用户ID: " + rs.getInt("user_id"));
                System.out.println("用户名: " + rs.getString("username"));
                System.out.println("图书ID: " + rs.getInt("book_id"));
                System.out.println("图书标题: " + rs.getString("book_title"));
                System.out.println("押金: " + rs.getDouble("book_deposit"));
                System.out.println("状态: " + rs.getString("status"));
                System.out.println("借阅时间: " + rs.getTimestamp("borrow_time"));

                Borrow borrow = new Borrow();
                borrow.setId(rs.getInt("id"));
                borrow.setUserId(rs.getInt("user_id"));
                borrow.setBookId(rs.getInt("book_id"));
                borrow.setUserName(rs.getString("username"));
                borrow.setBookTitle(rs.getString("book_title"));
                borrow.setBorrowTime(rs.getTimestamp("borrow_time"));
                borrow.setDueTime(rs.getTimestamp("due_time"));
                borrow.setReturnTime(rs.getTimestamp("return_time"));
                borrow.setStatus(rs.getString("status"));
                borrow.setRenewCount(rs.getInt("renew_count"));

                // 从book表获取deposit，使用别名
                borrow.setDeposit(rs.getDouble("book_deposit"));

                borrows.add(borrow);
            }

            System.out.println("=== 查询完成，共找到 " + count + " 条在借中的记录 ===");

        } catch (SQLException e) {
            System.err.println("=== 数据库查询异常 ===");
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return borrows;
    }

}