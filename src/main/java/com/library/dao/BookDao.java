package com.library.dao;

import com.library.entity.Book;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookDao {
    // 查询所有图书
    public List<Book> findAll() {
        System.out.println("=== BookDao.findAll() 被调用 ===");

        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DBUtil.getConnection();
            System.out.println("数据库连接成功");

            stmt = conn.createStatement();
            String sql = "SELECT * FROM book";
            System.out.println("执行SQL: " + sql);

            rs = stmt.executeQuery(sql);

            int count = 0;
            while (rs.next()) {
                count++;
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setCategory(rs.getString("category"));
                book.setAvailable(rs.getInt("available"));
                books.add(book);

                System.out.println("查询到图书#" + count + ": " + book.getTitle());
            }

            System.out.println("总共查询到 " + count + " 本图书");

        } catch (SQLException e) {
            System.out.println("数据库查询异常: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, stmt, rs);
        }

        System.out.println("返回图书列表，大小: " + books.size());
        return books;
    }
    // 根据图书ID查询图书
    public Book findById(int id) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        Book book = null;

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM book WHERE id = ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, id);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                book = new Book();
                book.setId(rs.getInt("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setCategory(rs.getString("category"));
                book.setAvailable(rs.getInt("available"));
                book.setDeposit(rs.getDouble("deposit"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return book;
    }
    // 按条件查询
    public List<Book> search(String keyword, String type) {
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        List<Book> books = new ArrayList<>();

        try {
            conn = DBUtil.getConnection();
            String sql = "SELECT * FROM book WHERE " + type + " LIKE ?";
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, "%" + keyword + "%");
            rs = pstmt.executeQuery();

            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setCategory(rs.getString("category"));
                book.setAvailable(rs.getInt("available"));
                books.add(book);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return books;
    }

    // 添加图书
    public boolean addBook(Book book) {
        String sql = "INSERT INTO book (title, author, category, available, deposit) VALUES (?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            System.out.println("=== 开始执行数据库插入 ===");
            System.out.println("SQL语句: " + sql);
            System.out.println("参数: title=" + book.getTitle() + ", author=" + book.getAuthor() +
                    ", category=" + book.getCategory() + ", available=" + book.getAvailable() +
                    ", deposit=" + book.getDeposit());

            conn = DBUtil.getConnection();
            System.out.println("数据库连接获取成功: " + (conn != null));

            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getCategory());
            pstmt.setInt(4, book.getAvailable());
            pstmt.setDouble(5, book.getDeposit());

            System.out.println("PreparedStatement参数设置完成，开始执行插入...");

            int result = pstmt.executeUpdate();
            System.out.println("数据库插入执行完成，影响行数: " + result);

            return result > 0;

        } catch (SQLException e) {
            System.out.println("=== 数据库操作异常 ===");
            System.out.println("SQL错误代码: " + e.getErrorCode());
            System.out.println("SQL状态: " + e.getSQLState());
            System.out.println("错误信息: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
            System.out.println("数据库资源已关闭");
        }
    }

    public int increaseAvailable(int bookId) {
        String sql = "UPDATE books SET available = available + 1 WHERE id = ?";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            return pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public int getTotalBooks() {
        String sql = "SELECT COUNT(*) as count FROM book";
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

    public boolean deleteBook(int bookId) {
        String sql = "DELETE FROM book WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM book ORDER BY id ASC";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Book book = new Book();
                book.setId(rs.getInt("id"));
                book.setTitle(rs.getString("title"));
                book.setAuthor(rs.getString("author"));
                book.setCategory(rs.getString("category"));
                book.setAvailable(rs.getInt("available"));
                book.setDeposit(rs.getInt("deposit"));
                list.add(book);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateAvailable(int bookId, int change) {
        String sql = "UPDATE book SET available = available + ? WHERE id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, change);
            pstmt.setInt(2, bookId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateBook(Book book) {
        String sql = "UPDATE book SET title = ?, author = ?, category = ?, available = ?, deposit = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getCategory());
            pstmt.setInt(4, book.getAvailable());
            pstmt.setDouble(5, book.getDeposit());
            pstmt.setInt(6, book.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            DBUtil.close(conn, pstmt, null);
        }
    }

}