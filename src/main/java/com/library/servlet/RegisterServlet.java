package com.library.servlet;

import com.library.dao.UserDao;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private UserDao userDao = new UserDao();
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 直接显示注册页面
        request.getRequestDispatcher("/jsp/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirm = request.getParameter("confirm");

        // 验证密码
        if (!password.equals(confirm)) {
            request.setAttribute("error", "两次密码不一致");
            request.getRequestDispatcher("/jsp/register.jsp").forward(request, response);
            return;
        }

        // 检查用户名是否存在
        if (userDao.checkUsername(username)) {
            request.setAttribute("error", "用户名已存在");
            request.getRequestDispatcher("/jsp/register.jsp").forward(request, response);
            return;
        }

        // 注册用户
        int result = userDao.register(username, password);

        if (result > 0) {
            // 注册成功，跳转到登录页
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp?msg=注册成功，请登录");
        } else {
            request.setAttribute("error", "注册失败");
            request.getRequestDispatcher("/jsp/register.jsp").forward(request, response);
        }
    }
}