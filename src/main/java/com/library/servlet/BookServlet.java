package com.library.servlet;

import com.library.dao.BookDao;
import com.library.entity.Book;
import com.library.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/book")
public class BookServlet extends HttpServlet {
    private BookDao bookDao = new BookDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        System.out.println("=== BookServlet: 处理图书列表请求 ===");

        // 检查用户是否登录
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            System.out.println("用户未登录，重定向到登录页");
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
            return;
        }

        User user = (User) session.getAttribute("user");
        System.out.println("当前用户: " + user.getUsername());

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");
        String keyword = request.getParameter("keyword");
        String type = request.getParameter("type");
        List<Book> books = null;

        // 如果有关键词，就搜索；否则显示全部
        if ("search".equals(action) && keyword != null && !keyword.trim().isEmpty()) {
            System.out.println("执行搜索: " + keyword + " (" + type + ")");
            books = bookDao.search(keyword.trim(), type);
            request.setAttribute("searchKeyword", keyword);
            request.setAttribute("searchType", type);
        } else {
            // 默认：总是显示所有图书
            System.out.println("显示所有图书");
            books = bookDao.findAll();
        }

        System.out.println("查询到图书数量: " + (books != null ? books.size() : 0));

        request.setAttribute("books", books);
        request.getRequestDispatcher("/jsp/bookList.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}