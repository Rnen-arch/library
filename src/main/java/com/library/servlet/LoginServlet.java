package com.library.servlet;

import com.library.dao.UserDao;
import com.library.entity.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    private UserDao userDao = new UserDao();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 设置编码
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        // 获取参数
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        System.out.println("=== 登录请求开始 ===");
        System.out.println("用户名: " + username);
        System.out.println("密码: " + password);

        // 验证用户
        User user = userDao.login(username, password);
        UserDao userDao = new UserDao();
        // ✅ 添加null检查
        if (user != null) {
            userDao.updateLastLoginTime(user.getId());

            // 登录成功，保存到session
            HttpSession session = request.getSession();
            session.setAttribute("user", user);

            if ("admin".equals(user.getRole())) {
                response.sendRedirect(request.getContextPath() + "/admin");
            } else {
                response.sendRedirect(request.getContextPath() + "/book");
            }

        } else {
            // ❌ 登录失败
            System.out.println("❌ 登录失败，用户名或密码错误");
            request.setAttribute("error", "用户名或密码错误");
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
        }
    }
}