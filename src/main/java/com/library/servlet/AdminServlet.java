package com.library.servlet;

import com.library.dao.*;
import com.library.entity.*;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private UserDao userDao = new UserDao();
    private BookDao bookDao = new BookDao();
    private BorrowDao borrowDao = new BorrowDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        String action = request.getParameter("action");
        String search = request.getParameter("search");

        // 检查是否为管理员
        if (user == null || !"admin".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
            return;
        }

        if (action == null || action.isEmpty()) {
            // 显示管理员主页
            showAdminHome(request, response);
        } else {
            switch (action) {
                case "users":
                    showUserManagement(request, response);
                    break;
                case "borrows":
                    showBorrowManagement(request, response);
                    break;
                case "books":
                    showBookManagement(request, response);
                    break;
                case "editBook":
                    showEditBookForm(request, response);
                    break;
                case "deleteBook":
                    deleteBook(request, response);
                    break;
                case "approveBorrow":
                    approveBorrow(request, response);
                    break;
                case "rejectBorrow":
                    rejectBorrow(request, response);
                    break;
                case "forceReturn":
                    forceReturnBook(request, response);
                    break;
                case "addBook":
                    showAddBookForm(request, response);
                    break;
                case "updateBalance":
                    updateUserBalance(request, response);
                    break;
                case "userDetail":
                    showUserDetail(request, response);
                    break;
                case "approveReservation":
                    approveReservation(request, response);
                    break;
                case "rejectReservation":
                    rejectReservation(request, response);
                    break;
                case "addUser":
                    showAddUserForm(request, response);
                    break;
                case "deleteUser":
                    deleteUser(request, response);
                    break;
                case "resetPassword":
                    resetUserPassword(request, response);
                default:
                    showAdminHome(request, response);
            }
        }
    }


    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession();

        User user = (User) session.getAttribute("user");
        String action = request.getParameter("action");

        // 检查是否为管理员
        if (user == null || !"admin".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
            return;
        }

        if (action == null || action.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin");
            return;
        }

        switch (action) {
            case "updateBalance":
                updateUserBalance(request, response);
                break;
            case "addBook":
                addBook(request, response);
                break;
            case "updateBook":
                updateBook(request, response);
                break;
            case "addUser":
                addUser(request, response);
                break;
            case "deleteBook":
                deleteBook(request, response);
            case "deleteUser":
                deleteUser(request, response);
                break;
            case "resetPassword":
                resetUserPassword(request, response);
                break;
            case "forceReturn":
                forceReturnBook(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin");
        }
    }

    // ============ 页面显示方法 ============
    private void showAdminHome(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        try {
            // 获取统计数据
            int totalUsers = userDao.getTotalUsers();
            int totalBooks = bookDao.getTotalBooks();
            int activeBorrows = borrowDao.getTotalActiveBorrows();
            int todayBorrows = borrowDao.getTodayBorrows();
            int overdueCount = borrowDao.getOverdueCount();
            // 创建 ReservationDao 实例
            ReservationDao reservationDao = new ReservationDao();
            int reservedBooks = reservationDao.getActiveReservationsCount();
            double totalIncome = borrowDao.getTotalIncome();

            // 获取最近活动
            List<Borrow> recentBorrows = borrowDao.getRecentBorrows(10);
            List<User> newUsers = userDao.getNewUsers(5);  // 确保有这行
            // 添加调试信息
            System.out.println("=== 实时统计信息 ===");
            System.out.println("总用户数: " + totalUsers);
            System.out.println("总图书数: " + totalBooks);
            System.out.println("在借数量: " + activeBorrows);
            System.out.println("今日借阅: " + todayBorrows);
            System.out.println("逾期数量: " + overdueCount);

            // 设置数据到request属性
            request.setAttribute("totalUsers", totalUsers);
            request.setAttribute("totalBooks", totalBooks);
            request.setAttribute("activeBorrows", activeBorrows);
            request.setAttribute("todayBorrows", todayBorrows);
            request.setAttribute("overdueCount", overdueCount);
            request.setAttribute("reservedBooks", reservedBooks);
            request.setAttribute("totalIncome", totalIncome);
            request.setAttribute("recentBorrows", recentBorrows);
            request.setAttribute("newUsers", newUsers);  // 现在 newUsers 已定义

            request.getRequestDispatcher("/jsp/admin/home.jsp").forward(request, response);

        } catch (Exception e) {
            // 正确的异常处理：选择一种方式
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "系统内部错误");
        }
    }

    private void showUserManagement(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String search = request.getParameter("search");
            UserDao userDao = new UserDao();
            List<User> users;

            if (search != null && !search.trim().isEmpty()) {
                // 执行搜索
                users = userDao.searchUsers(search.trim());
                request.setAttribute("searchKeyword", search.trim());
            } else {
                // 获取所有用户
                users = userDao.getAllUsers();
            }

            request.setAttribute("users", users);
            request.getRequestDispatcher("/jsp/admin/userManagement.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "加载用户数据失败: " + e.getMessage());
            request.getRequestDispatcher("/jsp/admin/userManagement.jsp").forward(request, response);
        }
    }


    private void showBorrowManagement(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            User currentUser = (User) request.getSession().getAttribute("user");
            if (currentUser == null || !"admin".equals(currentUser.getRole())) {
                response.sendRedirect(request.getContextPath() + "/login.jsp");
                return;
            }

            String filter = request.getParameter("filter");
            String search = request.getParameter("search");

            System.out.println("=== 开始加载借阅管理页面 ===");
            System.out.println("筛选条件: " + filter);
            System.out.println("搜索关键词: " + search);

            // 初始化DAO
            BorrowDao borrowDao = new BorrowDao();
            ReservationDao reservationDao = new ReservationDao();

            // 获取预约记录和借阅记录
            List<Map<String, Object>> reservations = new ArrayList<>();
            List<Borrow> borrows = new ArrayList<>();

            // 根据筛选条件获取数据
            if (filter == null || filter.isEmpty() || "all".equals(filter)) {
                System.out.println("查询全部记录");
                reservations = reservationDao.getAllReservations();
                borrows = borrowDao.getAllBorrows();
            } else if ("active".equals(filter)) {
                System.out.println("查询在借中记录");
                borrows = borrowDao.getActiveBorrows();
                System.out.println("在借中记录数量: " + borrows.size());
            } else if ("overdue".equals(filter)) {
                System.out.println("查询逾期记录");
                borrows = borrowDao.getOverdueBorrows();
            } else if ("reserved".equals(filter)) {
                System.out.println("查询预约记录");
                reservations = reservationDao.getAllReservations();
            }

            System.out.println("预约记录数量: " + reservations.size());
            System.out.println("借阅记录数量: " + borrows.size());

            // 设置属性
            request.setAttribute("borrows", borrows);
            request.setAttribute("reservations", reservations);
            request.setAttribute("currentFilter", filter);
            request.setAttribute("search", search);

            // 转发到JSP
            request.getRequestDispatcher("/jsp/admin/borrowManagement.jsp").forward(request, response);

        } catch (Exception e) {
            System.err.println("=== 加载借阅管理页面失败 ===");
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "加载借阅管理页面失败: " + e.getMessage());
        }
    }

    private void showBookManagement(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            String search = request.getParameter("search");
            List<Book> books = bookDao.getAllBooks();

            // 过滤图书（如果搜索）
            List<Book> filteredBooks = books;
            if (search != null && !search.trim().isEmpty()) {
                String searchTerm = search.toLowerCase();
                filteredBooks = new ArrayList<>();
                for (Book book : books) {
                    if (book.getTitle().toLowerCase().contains(searchTerm) ||
                            book.getAuthor().toLowerCase().contains(searchTerm) ||
                            book.getCategory().toLowerCase().contains(searchTerm)) {
                        filteredBooks.add(book);
                    }
                }
            }

            request.setAttribute("books", filteredBooks);
            request.setAttribute("search", search);

            request.getRequestDispatcher("/jsp/admin/bookManagement.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "加载图书管理页面失败: " + e.getMessage());
        }
    }

    private void showEditBookForm(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int bookId = Integer.parseInt(request.getParameter("id"));
            Book book = bookDao.findById(bookId);

            if (book == null) {
                response.sendRedirect(request.getContextPath() + "/admin?action=books&error=图书不存在");
                return;
            }

            request.setAttribute("book", book);
            request.getRequestDispatcher("/jsp/admin/editBook.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin?action=books&error=无效的图书ID");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin?action=books&error=加载编辑页面失败");
        }
    }

    private void showAddBookForm(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            request.getRequestDispatcher("/jsp/admin/addBook.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "加载添加图书页面失败: " + e.getMessage());
        }
    }

    private void showUserDetail(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int userId = Integer.parseInt(request.getParameter("id"));
            User user = userDao.findById(userId);

            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/admin?action=users&error=用户不存在");
                return;
            }

            // 获取用户的借阅记录
            List<Borrow> userBorrows = borrowDao.getBorrowsByUserId(userId);

            request.setAttribute("userDetail", user);
            request.setAttribute("userBorrows", userBorrows);
            request.getRequestDispatcher("/jsp/admin/userDetail.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin?action=users&error=加载用户详情失败");
        }
    }

    // ============ 业务操作方法 ============
    private void addUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            String role = request.getParameter("role");

            // 验证输入
            if (username == null || username.trim().isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/admin?action=addUser&error=" +
                        java.net.URLEncoder.encode("用户名不能为空", "UTF-8"));
                return;
            }
            if (password == null || password.trim().isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/admin?action=addUser&error=" +
                        java.net.URLEncoder.encode("密码不能为空", "UTF-8"));
                return;
            }

            // 检查用户名是否已存在
            if (userDao.checkUsername(username)) {
                response.sendRedirect(request.getContextPath() + "/admin?action=addUser&error=" +
                        java.net.URLEncoder.encode("用户名已存在", "UTF-8"));
                return;
            }

            // 添加用户
            boolean success = userDao.addUser(username, password, role);

            if (success) {
                String encodedMsg = java.net.URLEncoder.encode("用户添加成功", "UTF-8");
                response.sendRedirect(request.getContextPath() + "/admin?action=addUser&msg=" + encodedMsg);
            } else {
                String encodedError = java.net.URLEncoder.encode("用户添加失败", "UTF-8");
                response.sendRedirect(request.getContextPath() + "/admin?action=addUser&error=" + encodedError);
            }
        } catch (Exception e) {
            e.printStackTrace();
            String encodedError = java.net.URLEncoder.encode("系统错误", "UTF-8");
            response.sendRedirect(request.getContextPath() + "/admin?action=addUser&error=" + encodedError);
        }
    }
    /**
     * 显示添加用户表单
     */
    private void showAddUserForm(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        try {
            request.getRequestDispatcher("/jsp/admin/addUser.jsp").forward(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "加载添加用户页面失败");
        }
    }

    private void approveBorrow(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int borrowId = Integer.parseInt(request.getParameter("id"));
            Borrow borrow = borrowDao.findBorrowById(borrowId);

            if (borrow == null) {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=借阅记录不存在");
                return;
            }

            if (!"预约中".equals(borrow.getStatus())) {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=只能批准预约中的记录");
                return;
            }

            boolean success = borrowDao.updateBorrowStatus(borrowId, "借阅中");

            if (success) {
                // 更新图书库存
                Book book = bookDao.findById(borrow.getBookId());
                if (book != null) {
                    bookDao.updateAvailable(book.getId(), -1);
                }
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&msg=预约批准成功");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=批准失败，请稍后重试");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=无效的借阅ID");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=系统错误");
        }
    }

    private void rejectBorrow(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int borrowId = Integer.parseInt(request.getParameter("id"));
            Borrow borrow = borrowDao.findBorrowById(borrowId);

            if (borrow == null) {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=借阅记录不存在");
                return;
            }

            if (!"预约中".equals(borrow.getStatus())) {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=只能拒绝预约中的记录");
                return;
            }

            boolean success = borrowDao.deleteBorrow(borrowId);

            if (success) {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&msg=预约拒绝成功");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=拒绝失败，请稍后重试");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=无效的借阅ID");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=系统错误");
        }
    }

    private void forceReturnBook(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            // 获取参数，优先使用borrowId，没有则用id
            String borrowIdParam = request.getParameter("borrowId");
            if (borrowIdParam == null) {
                borrowIdParam = request.getParameter("id");
            }

            if (borrowIdParam == null || borrowIdParam.trim().isEmpty()) {
                String encodedError = java.net.URLEncoder.encode("借阅ID参数缺失", "UTF-8");
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=" + encodedError);
                return;
            }

            int borrowId = Integer.parseInt(borrowIdParam);
            Borrow borrow = borrowDao.findBorrowById(borrowId);

            if (borrow == null) {
                String encodedError = java.net.URLEncoder.encode("借阅记录不存在", "UTF-8");
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=" + encodedError);
                return;
            }

            if (!"借阅中".equals(borrow.getStatus()) && !"已逾期".equals(borrow.getStatus())) {
                String encodedError = java.net.URLEncoder.encode("只能强制归还在借或逾期中的记录", "UTF-8");
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=" + encodedError);
                return;
            }

            boolean success = borrowDao.forceReturn(borrowId);

            if (success) {
                // 更新图书库存
                Book book = bookDao.findById(borrow.getBookId());
                if (book != null) {
                    bookDao.updateAvailable(book.getId(), 1);
                }
                String encodedMsg = java.net.URLEncoder.encode("图书强制归还成功", "UTF-8");
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&msg=" + encodedMsg);
            } else {
                String encodedError = java.net.URLEncoder.encode("强制归还失败，请稍后重试", "UTF-8");
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=" + encodedError);
            }
        } catch (NumberFormatException e) {
            String encodedError = java.net.URLEncoder.encode("无效的借阅ID格式", "UTF-8");
            response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=" + encodedError);
        } catch (Exception e) {
            e.printStackTrace();
            String encodedError = java.net.URLEncoder.encode("系统错误", "UTF-8");
            response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=" + encodedError);
        }
    }

    private void deleteBook(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        // 创建响应对象
        java.util.Map<String, Object> result = new java.util.HashMap<>();

        try {
            // 获取图书ID
            String idParam = request.getParameter("id");
            if (idParam == null || idParam.trim().isEmpty()) {
                result.put("success", false);
                result.put("message", "未提供图书ID");
                out.print(new org.json.JSONObject(result).toString());
                return;
            }

            int bookId = Integer.parseInt(idParam);
            System.out.println("=== 开始删除图书，ID: " + bookId + " ===");

            // 检查图书是否存在
            Book book = bookDao.findById(bookId);
            if (book == null) {
                result.put("success", false);
                result.put("message", "图书不存在");
                out.print(new org.json.JSONObject(result).toString());
                return;
            }

            String bookTitle = book.getTitle();
            System.out.println("删除图书: " + bookTitle);

            // 执行删除
            boolean success = bookDao.deleteBook(bookId);

            if (success) {
                System.out.println("✅ 删除成功");
                result.put("success", true);
                result.put("message", "删除成功");
                result.put("bookTitle", bookTitle);
            } else {
                System.out.println("❌ 删除失败");
                result.put("success", false);
                result.put("message", "删除失败");
            }

            // 输出JSON响应
            String jsonResponse = new org.json.JSONObject(result).toString();
            System.out.println("返回响应: " + jsonResponse);
            out.print(jsonResponse);

        } catch (NumberFormatException e) {
            System.out.println("❌ 数字格式错误: " + e.getMessage());
            result.put("success", false);
            result.put("message", "无效的图书ID格式");
            out.print(new org.json.JSONObject(result).toString());
        } catch (Exception e) {
            System.out.println("❌ 系统错误: " + e.getMessage());
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "系统错误: " + e.getMessage());
            out.print(new org.json.JSONObject(result).toString());
        } finally {
            out.flush();
            out.close();
        }
    }

    private void updateUserBalance(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int userId = Integer.parseInt(request.getParameter("id"));
            double balance = Double.parseDouble(request.getParameter("balance"));

            User user = userDao.findById(userId);
            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/admin?action=users&error=用户不存在");
                return;
            }

            if (balance < 0) {
                response.sendRedirect(request.getContextPath() + "/admin?action=users&error=余额不能为负数");
                return;
            }

            boolean success = userDao.updateBalance(userId, balance);

            if (success) {
                response.sendRedirect(request.getContextPath() + "/admin?action=users&msg=用户余额更新成功");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin?action=users&error=余额更新失败，请稍后重试");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin?action=users&error=无效的用户ID或余额格式");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin?action=users&error=系统错误");
        }
    }

    private void addBook(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            // 获取表单数据
            String title = request.getParameter("title");
            String author = request.getParameter("author");
            String category = request.getParameter("category");
            int available = Integer.parseInt(request.getParameter("available"));
            double deposit = Double.parseDouble(request.getParameter("deposit"));

            System.out.println("=== 开始添加图书 ===");
            System.out.println("接收到的表单数据:");
            System.out.println("书名: " + title);
            System.out.println("作者: " + author);
            System.out.println("分类: " + category);
            System.out.println("库存: " + available);
            System.out.println("押金: " + deposit);

            // 创建图书对象
            Book book = new Book();
            book.setTitle(title);
            book.setAuthor(author);
            book.setCategory(category);
            book.setAvailable(available);
            book.setDeposit(deposit);

            System.out.println("图书对象创建成功，开始调用DAO...");

            // 调用DAO添加图书
            boolean success = bookDao.addBook(book);

            System.out.println("DAO返回结果: " + success);

            if (success) {
                System.out.println("=== 图书添加成功 ===");
                showSuccessPage(request, response, "添加成功", "图书《" + title + "》已成功添加到数据库",
                        request.getContextPath() + "/admin?action=books");
            } else {
                System.out.println("=== 图书添加失败 ===");
                showErrorPage(request, response, "添加失败", "图书添加失败，请检查数据库连接或表结构",
                        request.getContextPath() + "/admin?action=addBook");
            }
        } catch (Exception e) {
            System.out.println("=== 添加过程中出现异常 ===");
            e.printStackTrace();
            showErrorPage(request, response, "系统错误", "添加过程中出现错误: " + e.getMessage(),
                    request.getContextPath() + "/admin?action=addBook");
        }
    }

    private void updateBook(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            // 获取表单数据
            int bookId = Integer.parseInt(request.getParameter("id"));
            String title = request.getParameter("title");
            String author = request.getParameter("author");
            String category = request.getParameter("category");
            int available = Integer.parseInt(request.getParameter("available"));
            double deposit = Double.parseDouble(request.getParameter("deposit"));

            System.out.println("开始编辑图书: ID=" + bookId + ", 书名=" + title);

            // 创建图书对象
            Book book = new Book();
            book.setId(bookId);
            book.setTitle(title);
            book.setAuthor(author);
            book.setCategory(category);
            book.setAvailable(available);
            book.setDeposit(deposit);

            // 调用DAO更新图书
            boolean success = bookDao.updateBook(book);

            if (success) {
                System.out.println("图书编辑成功");
                // 显示成功页面，3秒后自动返回图书管理界面
                showSuccessPage(request, response, "编辑成功",
                        "图书《" + title + "》已成功更新",
                        request.getContextPath() + "/admin?action=books");
            } else {
                System.out.println("图书编辑失败");
                showErrorPage(request, response, "编辑失败",
                        "图书编辑失败，请稍后重试",
                        request.getContextPath() + "/admin?action=editBook&id=" + bookId);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showErrorPage(request, response, "系统错误",
                    "编辑过程中出现错误: " + e.getMessage(),
                    request.getContextPath() + "/admin?action=books");
        }
    }

    private void deleteUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int userId = Integer.parseInt(request.getParameter("id"));
            User user = userDao.findById(userId);

            if (user == null) {
                // URL 编码中文字符
                String errorMsg = java.net.URLEncoder.encode("用户不存在", "UTF-8");
                response.sendRedirect(request.getContextPath() +
                        "/admin?action=users&error=" + errorMsg);
                return;
            }

            // 检查用户是否有未归还的图书
            List<Borrow> userBorrows = borrowDao.getBorrowsByUserId(userId);
            boolean hasActiveBorrows = false;
            for (Borrow borrow : userBorrows) {
                if ("借阅中".equals(borrow.getStatus()) || "预约中".equals(borrow.getStatus())) {
                    hasActiveBorrows = true;
                    break;
                }
            }

            if (hasActiveBorrows) {
                String errorMsg = java.net.URLEncoder.encode("用户有未归还的图书或预约，无法删除", "UTF-8");
                response.sendRedirect(request.getContextPath() +
                        "/admin?action=users&error=" + errorMsg);
                return;
            }

            // 不能删除管理员账户
            if ("admin".equals(user.getRole())) {
                String errorMsg = java.net.URLEncoder.encode("不能删除管理员账户", "UTF-8");
                response.sendRedirect(request.getContextPath() +
                        "/admin?action=users&error=" + errorMsg);
                return;
            }

        boolean success= userDao.deleteUser(userId);

            if (success) {
                String msg = java.net.URLEncoder.encode("用户删除成功", "UTF-8");
                response.sendRedirect(request.getContextPath() +
                        "/admin?action=users&msg=" + msg);
            } else {
                String errorMsg = java.net.URLEncoder.encode("删除失败，请稍后重试", "UTF-8");
                response.sendRedirect(request.getContextPath() +
                        "/admin?action=users&error=" + errorMsg);
            }
        } catch (NumberFormatException e) {
            String errorMsg = java.net.URLEncoder.encode("无效的用户ID", "UTF-8");
            response.sendRedirect(request.getContextPath() +
                    "/admin?action=users&error=" + errorMsg);
        } catch (Exception e) {
            e.printStackTrace();
            String errorMsg = java.net.URLEncoder.encode("系统错误", "UTF-8");
            response.sendRedirect(request.getContextPath() +
                    "/admin?action=users&error=" + errorMsg);
        }
    }

    private void resetUserPassword(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int userId = Integer.parseInt(request.getParameter("id"));
            User user = userDao.findById(userId);

            if (user == null) {
                response.sendRedirect(request.getContextPath() + "/admin?action=users&error=用户不存在");
                return;
            }

            // 重置密码为默认密码
            boolean success = userDao.resetPassword(userId, "123456"); // 默认密码

            if (success) {
                response.sendRedirect(request.getContextPath() + "/admin?action=users&msg=用户密码重置成功（新密码：123456）");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin?action=users&error=密码重置失败，请稍后重试");
            }
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin?action=users&error=无效的用户ID");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin?action=users&error=系统错误");
        }
    }
    private void approveReservation(HttpServletRequest request, HttpServletResponse response)
        throws IOException {
        try {
            int reservationId = Integer.parseInt(request.getParameter("id"));

            ReservationDao reservationDao = new ReservationDao();
            boolean success = reservationDao.approveReservation(reservationId);

            if (success) {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&msg=预约批准成功");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=批准失败，可能图书库存不足或预约状态不正确");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=系统错误");
        }
    }

    private void rejectReservation(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            int reservationId = Integer.parseInt(request.getParameter("id"));

            ReservationDao reservationDao = new ReservationDao();
            boolean success = reservationDao.rejectReservation(reservationId);

            if (success) {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&msg=预约拒绝成功");
            } else {
                response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=拒绝失败，预约可能已被处理");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/admin?action=borrows&error=系统错误");
        }
    }


    // ============ 工具方法 ============

    private String escapeHtml(String str) {
        if (str == null) return "";
        return str.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
    /**
     * 显示成功页面，3秒后自动跳转
     */
    private void showSuccessPage(HttpServletRequest request, HttpServletResponse response, String title, String message, String redirectUrl)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String contextPath = request.getContextPath();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("    <meta charset='UTF-8'>");
        out.println("    <title>" + title + "</title>");
        out.println("    <style>");
        out.println("        body { font-family: Arial, sans-serif; text-align: center; margin-top: 100px; background: #f5f5f5; }");
        out.println("        .success-box { background: #dff0d8; border: 1px solid #d6e9c6; color: #3c763d; padding: 30px; border-radius: 5px; display: inline-block; }");
        out.println("        .countdown { color: #31708f; margin-top: 15px; font-size: 14px; }");
        out.println("        a { color: #337ab7; text-decoration: none; margin: 0 10px; }");
        out.println("    </style>");
        out.println("</head>");
        out.println("<body>");
        out.println("    <div class='success-box'>");
        out.println("        <h2>✅ " + title + "</h2>");
        out.println("        <p>" + message + "</p>");
        out.println("        <div class='countdown' id='countdown'>3秒后自动返回图书管理页面...</div>");
        out.println("        <p>");
        out.println("            <a href='" + redirectUrl + "'>立即返回</a> | ");
        out.println("            <a href='" + contextPath + "/admin?action=addBook'>继续添加</a>");
        out.println("        </p>");
        out.println("    </div>");
        out.println("    <script>");
        out.println("        let seconds = 3;");
        out.println("        const countdownElement = document.getElementById('countdown');");
        out.println("        const timer = setInterval(function() {");
        out.println("            seconds--;");
        out.println("            countdownElement.textContent = seconds + '秒后自动返回图书管理页面...';");
        out.println("            if (seconds <= 0) {");
        out.println("                clearInterval(timer);");
        out.println("                window.location.href = '" + redirectUrl + "';");
        out.println("            }");
        out.println("        }, 1000);");
        out.println("    </script>");
        out.println("</body>");
        out.println("</html>");
    }

    /**
     * 显示错误页面
     */
    private void showErrorPage(HttpServletRequest request, HttpServletResponse response, String title, String message, String redirectUrl)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        String contextPath = request.getContextPath();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("    <meta charset='UTF-8'>");
        out.println("    <title>" + title + "</title>");
        out.println("    <style>");
        out.println("        body { font-family: Arial, sans-serif; text-align: center; margin-top: 100px; background: #f5f5f5; }");
        out.println("        .error-box { background: #f2dede; border: 1px solid #ebccd1; color: #a94442; padding: 30px; border-radius: 5px; display: inline-block; }");
        out.println("        a { color: #337ab7; text-decoration: none; margin: 0 10px; }");
        out.println("    </style>");
        out.println("</head>");
        out.println("<body>");
        out.println("    <div class='error-box'>");
        out.println("        <h2>❌ " + title + "</h2>");
        out.println("        <p>" + message + "</p>");
        out.println("        <p>");
        out.println("            <a href='" + redirectUrl + "'>返回重试</a> | ");
        out.println("            <a href='" + contextPath + "/admin?action=books'>返回图书管理</a>");
        out.println("        </p>");
        out.println("    </div>");
        out.println("</body>");
        out.println("</html>");
    }
}