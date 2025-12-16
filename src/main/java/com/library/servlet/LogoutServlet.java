package com.library.servlet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;

@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // 1. 销毁session（退出登录）
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate(); // 使当前session失效
        }

        // 2. 重定向到登录页（不需要logout.jsp）
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
    }
}