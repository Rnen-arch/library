package com.library.servlet;

import com.library.dao.ReservationDao;
import com.library.entity.Borrow;
import com.library.entity.User;
import com.library.entity.Reservation;
import com.library.dao.BorrowDao;
import com.library.dao.UserDao;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/userReservation")
public class UserReservationServlet extends HttpServlet {
    private ReservationDao reservationDao = new ReservationDao();
    private BorrowDao borrowDao = new BorrowDao();
    private UserDao userDao = new UserDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        // 检查用户是否登录
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
            return;
        }

        String action = request.getParameter("action");
        if (action == null || action.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/borrow?action=myBorrow");
            return;
        }

        try {
            switch (action) {
                case "cancel":
                    cancelReservation(request, response, user);
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/borrow?action=myBorrow");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/borrow?action=myBorrow&error=系统错误");
        }
    }

    /**
     * 用户取消预约 - 只取消预约记录
     */
    private void cancelReservation(HttpServletRequest request, HttpServletResponse response, User user)
            throws IOException, ServletException {
        try {
            int reservationId = Integer.parseInt(request.getParameter("id"));

            // 验证预约是否存在
            Reservation reservation = reservationDao.getReservationById(reservationId);
            if (reservation == null) {
                request.setAttribute("error", "预约记录不存在");
                forwardToMyBorrow(request, response, user);
                return;
            }

            // 检查权限
            if (reservation.getUser_id() != user.getId()) {
                request.setAttribute("error", "无权操作此预约");
                forwardToMyBorrow(request, response, user);
                return;
            }

            // 检查状态
            String status = reservation.getStatus();
            if (status != null && !"预约中".equals(status)) {
                request.setAttribute("error", "只能取消预约中的记录");
                forwardToMyBorrow(request, response, user);
                return;
            }

            // 执行取消（只更新预约状态，不操作书籍表）
            boolean success = reservationDao.cancelReservation(reservationId, user.getId());

            if (success) {
                request.setAttribute("msg", "预约取消成功");
            } else {
                request.setAttribute("error", "取消预约失败，请稍后重试");
            }

            forwardToMyBorrow(request, response, user);

        } catch (NumberFormatException e) {
            request.setAttribute("error", "无效的预约ID");
            forwardToMyBorrow(request, response, user);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "系统错误");
            forwardToMyBorrow(request, response, user);
        }
    }

    /**
     * 转发到我的借阅页面
     */
    private void forwardToMyBorrow(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        try {
            // 加载数据
            List<Borrow> borrows = borrowDao.getUserBorrows(user.getId());
            List<Reservation> reservations = reservationDao.getUserReservations(user.getId());
            Double balance = userDao.getBalance(user.getId());

            request.setAttribute("borrows", borrows);
            request.setAttribute("reservations", reservations);
            request.setAttribute("balance", balance != null ? balance : 0.0);

            request.getRequestDispatcher("/jsp/myBorrow.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect(request.getContextPath() + "/error.jsp");
        }
    }
}