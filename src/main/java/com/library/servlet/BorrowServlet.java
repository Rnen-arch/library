package com.library.servlet;

import com.library.dao.BookDao;
import com.library.dao.BorrowDao;
import com.library.dao.ReservationDao;
import com.library.entity.Book;
import com.library.entity.Borrow;
import com.library.entity.Reservation;
import com.library.entity.User;
import com.library.dao.UserDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

@WebServlet("/borrow")
public class BorrowServlet extends HttpServlet {
    private BorrowDao borrowDao = new BorrowDao();
    private BookDao bookDao = new BookDao();
    private UserDao userDao = new UserDao();
    private ReservationDao reservationDao=new ReservationDao();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        try {
            switch (action) {
                case "borrow": doBorrow(request, response, user); break;
                case "myBorrows": showMyBorrows(request, response, user); break;
                case "renew": doRenew(request, response, user); break;
                case "return": doReturn(request, response, user); break;
                case "lost": doLost(request, response, user); break;
                case "recharge": doRecharge(request, response, user); break;
                case "reserve": doReserve(request, response, user);break;
                default: showMyBorrows(request, response, user);
            }
        } catch (Exception e) {
            showError(response, e.getMessage());
        }
    }

    // ============ 1. 借阅功能 ============
    private void doBorrow(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        int bookId = Integer.parseInt(request.getParameter("bookId"));
        Book book = bookDao.findById(bookId);

        if (book == null || book.getAvailable() <= 0) {
            showMessage(response, "借阅失败", "图书不存在或已借完");
            return;
        }

        // 检查余额是否足够
        double balance = userDao.getBalance(user.getId());
        if (balance < book.getDeposit()) {
            showMessage(response, "余额不足",
                    String.format("需要押金: %.2f元<br>当前余额: %.2f元",
                            book.getDeposit(), balance));
            return;
        }

        // 允许借阅相同的书
        boolean success = borrowDao.borrowBook(user.getId(), bookId, book.getDeposit());

        if (success) {
            userDao.updateBalance(user.getId(), balance - book.getDeposit());
            showMessage(response, "借阅成功",
                    String.format("书籍: 《%s》<br>借阅成功！", book.getTitle()));
        } else {
            showMessage(response, "借阅失败", "请稍后重试");
        }
    }

    // ============ 2. 显示我的借阅  ============
    private void showMyBorrows(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {

        System.out.println("=== 开始查询用户借阅记录 ===");

        try {
            // 1. 获取用户余额
            double balance = userDao.getBalance(user.getId());
            System.out.println("用户余额: " + balance);

            // 2. 获取借阅记录
            List<Borrow> borrows = borrowDao.getUserBorrows(user.getId());
            System.out.println("借阅记录数量: " + (borrows != null ? borrows.size() : 0));

            // 3. 获取预约记录
            List<Reservation> reservations = reservationDao.getUserReservations(user.getId());
            System.out.println("预约记录数量: " + (reservations != null ? reservations.size() : 0));

            // 4. 处理逾期状态
            Date now = new Date();
            if (borrows != null) {
                for (Borrow borrow : borrows) {
                    if ("借阅中".equals(borrow.getStatus()) && now.after(borrow.getDueTime())) {
                        borrow.setStatus("已逾期");
                    }
                }
            }

            // 5. 设置属性
            request.setAttribute("borrows", borrows);
            request.setAttribute("reservations", reservations);
            request.setAttribute("balance", balance);

            // 6. 转发到JSP
            String jspPath = "/jsp/myBorrow.jsp";
            System.out.println("准备转发到JSP: " + jspPath);

            // 调试：检查文件是否存在
            String realPath = getServletContext().getRealPath(jspPath);
            System.out.println("JSP真实路径: " + realPath);

            File jspFile = new File(realPath);
            if (jspFile.exists()) {
                System.out.println("✅ JSP文件存在，准备转发");
            } else {
                System.err.println("❌ JSP文件不存在，路径: " + realPath);
            }

            // 7. 转发
            request.getRequestDispatcher(jspPath).forward(request, response);

            System.out.println("=== 转发完成 ===");

        } catch (Exception e) {
            System.err.println("系统错误: " + e.getMessage());
            e.printStackTrace();

            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<h1>系统错误</h1>");
            out.println("<p>" + e.getMessage() + "</p>");
        }
    }

    // ============ 3. 续借功能 ============
    private void doRenew(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        int borrowId = Integer.parseInt(request.getParameter("id"));
        Borrow borrow = borrowDao.findBorrowById(borrowId);

        if (borrow == null) {
            showMessage(response, "续借失败", "借阅记录不存在");
            return;
        }

        // 只检查这条记录是否属于当前用户
        if (borrow.getUserId() != user.getId()) {
            showMessage(response, "续借失败", "无权操作此记录");
            return;
        }

        // 只检查这条记录的状态
        if (!"借阅中".equals(borrow.getStatus())) {
            showMessage(response, "续借失败", "只有借阅中的图书才能续借");
            return;
        }

        // 只检查这条记录的续借次数
        if (borrow.getRenewCount() >= 3) {
            showMessage(response, "续借失败", "已达最大续借次数（3次）");
            return;
        }

        double balance = userDao.getBalance(user.getId());
        if (balance < 3.0) {
            showMessage(response, "余额不足", "需要3元续借费");
            return;
        }

        boolean success = borrowDao.renewBook(borrowId);

        if (success) {
            // 扣除续借费
            userDao.updateBalance(user.getId(), balance - 3.0);

            // 重新获取更新后的记录
            Borrow updated = borrowDao.findBorrowById(borrowId);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

            // 显示更新后的续借次数
            showMessage(response, "续借成功",
                    String.format("书籍: 《%s》<br>新还书日期: %s<br>续借次数: %d/3<br>已扣除3元",
                            updated.getBookTitle(), sdf.format(updated.getDueTime()), updated.getRenewCount()));
        } else {
            showMessage(response, "续借失败", "请重试");
        }
    }

    // ============ 4. 归还功能 ============
    private void doReturn(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        int borrowId = Integer.parseInt(request.getParameter("id"));
        Borrow borrow = borrowDao.findBorrowById(borrowId);

        if (borrow == null) {
            showMessage(response, "归还失败", "借阅记录不存在");
            return;
        }

        // 只检查这条记录是否属于当前用户
        if (borrow.getUserId() != user.getId()) {
            showMessage(response, "归还失败", "无权操作此记录");
            return;
        }

        // 只检查这条记录是否可以归还
        if (!"借阅中".equals(borrow.getStatus()) && !"已逾期".equals(borrow.getStatus())) {
            showMessage(response, "归还失败", "无法归还此书籍");
            return;
        }

        // 计算这条记录的逾期费用
        double overdueFee = 0;
        Date now = new Date();
        if (now.after(borrow.getDueTime())) {
            long days = (now.getTime() - borrow.getDueTime().getTime()) / (1000 * 3600 * 24);
            overdueFee = days * 1.0;
        }

        boolean success = borrowDao.returnBook(borrowId, overdueFee);

        if (success) {
            // 退还这条记录的押金
            double balance = userDao.getBalance(user.getId());
            double newBalance = balance + borrow.getDeposit() - overdueFee;
            userDao.updateBalance(user.getId(), newBalance);

            String message = "书籍: 《" + borrow.getBookTitle() + "》<br>押金退还: " + borrow.getDeposit() + "元";
            if (overdueFee > 0) {
                message += "<br>逾期扣费: " + overdueFee + "元";
            }
            showMessage(response, "归还成功", message);
        } else {
            showMessage(response, "归还失败", "请重试");
        }
    }

    // ============ 5. 丢失处理 ============
    private void doLost(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        int borrowId = Integer.parseInt(request.getParameter("id"));
        Borrow borrow = borrowDao.findBorrowById(borrowId);

        if (borrow == null || borrow.getUserId() != user.getId()) {
            showMessage(response, "操作失败", "无权操作");
            return;
        }

        double compensation = borrow.getDeposit() * 5;
        double balance = userDao.getBalance(user.getId());

        if (balance < compensation) {
            showMessage(response, "余额不足", "需要赔偿金: " + compensation + "元");
            return;
        }

        boolean success = borrowDao.reportLost(borrowId);

        if (success) {
            userDao.updateBalance(user.getId(), balance - compensation);
            showMessage(response, "丢失处理完成", "赔偿金: " + compensation + "元");
        } else {
            showMessage(response, "处理失败", "请重试");
        }
    }

    // ============ 6. 充值功能 ============
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }

        if ("recharge".equals(action)) {
            doRecharge(request, response, user);
        }
    }

    // 预约方法
    private void doReserve(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        System.out.println("=== 开始预约流程 ===");

        try {
            // 获取参数
            String bookIdParam = request.getParameter("bookId");
            System.out.println("接收到的bookId参数: " + bookIdParam);

            int bookId = Integer.parseInt(bookIdParam);
            System.out.println("用户ID: " + user.getId() + ", 用户名: " + user.getUsername());
            System.out.println("图书ID: " + bookId);

            // ✅ 调用预约方法
            System.out.println("准备调用 borrowDao.reserveBook()...");
            boolean success = borrowDao.reserveBook(user.getId(), bookId);
            System.out.println("borrowDao.reserveBook() 返回结果: " + success);

            if (success) {
                System.out.println("✅ 预约成功，显示成功页面");
                // 显示成功页面
                response.setContentType("text/html;charset=UTF-8");
                PrintWriter out = response.getWriter();

                out.println("<!DOCTYPE html>");
                out.println("<html>");
                out.println("<head>");
                out.println("<meta charset='UTF-8'>");
                out.println("<title>预约成功</title>");
                out.println("<style>");
                out.println("body { font-family: Arial; text-align: center; margin-top: 100px; background: #f5f5f5; }");
                out.println(".success { background: white; border: 2px solid #4CAF50; padding: 40px; border-radius: 10px; display: inline-block; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }");
                out.println("h2 { color: #4CAF50; }");
                out.println(".btn { display: inline-block; margin: 10px; padding: 12px 24px; background: #4CAF50; color: white; text-decoration: none; border-radius: 5px; font-size: 16px; }");
                out.println("</style>");
                out.println("</head>");
                out.println("<body>");
                out.println("<div class='success'>");
                out.println("<h2>✅ 预约成功</h2>");
                out.println("<p>您的预约已成功提交！</p>");
                out.println("<p>有可借副本时我们会通知您。</p>");
                out.println("<div style='margin-top: 20px;'>");
                out.println("<a href='book' class='btn'>📚 继续浏览</a>");
                out.println("<a href='borrow?action=myBorrows' class='btn'>📋 我的预约</a>");
                out.println("</div>");
                out.println("</div>");
                out.println("</body>");
                out.println("</html>");
            } else {
                System.out.println("❌ 预约失败，显示失败页面");
                response.setContentType("text/html;charset=UTF-8");
                PrintWriter out = response.getWriter();
                out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>预约失败</title></head><body>");
                out.println("<h2 style='color: red; text-align: center; margin-top: 100px;'>❌ 预约失败</h2>");
                out.println("<p style='text-align: center;'>请稍后重试</p>");
                out.println("<p style='text-align: center;'><a href='book'>返回图书列表</a></p>");
                out.println("</body></html>");
            }

        } catch (Exception e) {
            System.out.println("❌ 预约过程异常: " + e.getMessage());
            e.printStackTrace();
            // 显示错误页面
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>系统错误</title></head><body>");
            out.println("<h2 style='color: red; text-align: center; margin-top: 100px;'>❌ 系统错误</h2>");
            out.println("<p style='text-align: center;'>错误信息: " + e.getMessage() + "</p>");
            out.println("</body></html>");
        }
    }

    private void doRecharge(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException {
        try {
            double amount = Double.parseDouble(request.getParameter("amount"));

            if (amount <= 0) {
                showMessage(response, "充值失败", "金额必须大于0");
                return;
            }

            double currentBalance = userDao.getBalance(user.getId());
            double newBalance = currentBalance + amount;

            userDao.updateBalance(user.getId(), newBalance);

            // 记录财务记录
            borrowDao.addFinance(user.getId(), "账户充值", amount);

            response.sendRedirect("borrow?action=myBorrows");

        } catch (NumberFormatException e) {
            showMessage(response, "充值失败", "请输入有效金额");
        }
    }


    // ============ 7. 工具方法 ============
    private void showMessage(HttpServletResponse response, String title, String content)
            throws IOException {
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>" + title + "</title>");
        out.println("<style>");
        out.println("body { font-family: Arial; text-align: center; margin-top: 100px; }");
        out.println(".message { background: #e8f5e8; border: 1px solid #4CAF50; padding: 20px; border-radius: 5px; display: inline-block; }");
        out.println(".error { background: #ffe6e6; border-color: #f44336; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");

        boolean isError = title.contains("失败") || title.contains("错误") || title.contains("不足");
        String cssClass = isError ? "message error" : "message";

        out.println("<div class='" + cssClass + "'>");
        out.println("<h3>" + title + "</h3>");
        out.println("<p>" + content.replace("\n", "<br>") + "</p>");
        out.println("</div>");

        out.println("<script>");
        out.println("setTimeout(function(){ history.back(); }, 2000);");
        out.println("</script>");

        out.println("</body>");
        out.println("</html>");
    }

    private void showError(HttpServletResponse response, String message) throws IOException {
        showMessage(response, "系统错误", message);
    }
}