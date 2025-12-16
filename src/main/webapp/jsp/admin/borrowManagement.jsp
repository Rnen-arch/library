<%@ page import="com.library.entity.Borrow" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="com.library.entity.User" %>
<%@ page import="java.util.Map" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>借阅管理</title>
    <style>
        body { font-family: Arial; margin: 20px; background: white; color: #333; }
        h1 { color: #4CAF50; border-bottom: 2px solid #4CAF50; padding-bottom: 10px; }
        table { width: 100%; border-collapse: collapse; margin: 20px 0; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background: #f8f9fa; color: #4CAF50; }
        .btn { padding: 6px 12px; text-decoration: none; border-radius: 4px; margin: 0 5px; }
        .btn-approve { background: #4CAF50; color: white; }
        .btn-reject { background: #F44336; color: white; }
        .btn-return { background: #2196F3; color: white; }
        .filter-tabs { margin: 20px 0; display: flex; flex-wrap: wrap; gap: 10px; }
        .filter-tabs a { padding: 8px 16px; text-decoration: none; border-radius: 4px; background: #f8f9fa; color: #333; border: 1px solid #ddd; }
        .filter-tabs a.active { background: #4CAF50; color: white; border-color: #4CAF50; }
        .menu { margin: 20px 0; }
        .menu a { margin-right: 15px; color: #4CAF50; text-decoration: none; }
        .status { padding: 4px 8px; border-radius: 4px; font-size: 12px; }
        .status-借阅中 { background: #e8f5e8; color: #2e7d32; }
        .status-已逾期 { background: #ffebee; color: #c62828; }
        .status-预约中 { background: #fff3e0; color: #ef6c00; }
        .status-已归还 { background: #e3f2fd; color: #1565c0; }
        tr:hover { background-color: #f5f5f5; }
    </style>
</head>
<body>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null || !"admin".equals(currentUser.getRole())) {
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
%>

<h1>📊 借阅管理</h1>
<div class="menu">
    <a href="${pageContext.request.contextPath}/admin">← 返回管理员面板</a>
</div>

<div class="filter-tabs">
    <a href="${pageContext.request.contextPath}/admin?action=borrows"
       class="<%= request.getAttribute("currentFilter") == null ? "active" : "" %>">全部记录</a>
    <a href="${pageContext.request.contextPath}/admin?action=borrows&filter=active"
       class="<%= "active".equals(request.getAttribute("currentFilter")) ? "active" : "" %>">在借中</a>
    <a href="${pageContext.request.contextPath}/admin?action=borrows&filter=overdue"
       class="<%= "overdue".equals(request.getAttribute("currentFilter")) ? "active" : "" %>">已逾期</a>
    <a href="${pageContext.request.contextPath}/admin?action=borrows&filter=reserved"
       class="<%= "reserved".equals(request.getAttribute("currentFilter")) ? "active" : "" %>">预约中</a>
</div>

<%
    // 获取数据
    List<Borrow> borrows = (List<Borrow>) request.getAttribute("borrows");
    List<Map<String, Object>> reservations = (List<Map<String, Object>>) request.getAttribute("reservations");
    String filter = (String) request.getAttribute("currentFilter");
    String search = (String) request.getAttribute("search");

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd");
%>

<!-- 预约记录表格 -->
<%
    if (reservations != null && !reservations.isEmpty()) {
%>
<h2>📅 预约记录</h2>
<table>
    <tr>
        <th>ID</th><th>用户</th><th>图书</th><th>预约时间</th>
        <th>状态</th><th>押金</th><th>操作</th>
    </tr>
    <%
        for (Map<String, Object> reservation : reservations) {
            String reserveTimeStr = reservation.get("reserve_time") != null ?
                    sdf.format(reservation.get("reserve_time")) : "";
    %>
    <tr>
        <td><%= reservation.get("id") %></td>
        <td><%= reservation.get("username") != null ? reservation.get("username") : "未知" %></td>
        <td><%= reservation.get("book_title") != null ? reservation.get("book_title") : "未知" %></td>
        <td><%= reserveTimeStr %></td>
        <td>
    <span class="status status-预约中">
        <%= reservation.get("status") != null ? reservation.get("status") : "预约中" %>
    </span>
        </td>
        <td><%= String.format("%.2f元", reservation.get("deposit")) %></td>
        <td>
            <a class="btn btn-approve"
               href="${pageContext.request.contextPath}/admin?action=approveReservation&id=<%= reservation.get("id") %>"
               onclick="return confirm('确认批准预约？')">批准</a>
            <a class="btn btn-reject"
               href="${pageContext.request.contextPath}/admin?action=rejectReservation&id=<%= reservation.get("id") %>"
               onclick="return confirm('确认拒绝预约？')">拒绝</a>
        </td>
    </tr>
    <%
        }
    %>
</table>
<%
} else if ("reserved".equals(filter)) {
%>
<p style="color: #666; text-align: center; padding: 20px;">
    暂无预约记录
</p>
<%
    }
%>

<!-- 借阅记录表格 -->
<%
    if (borrows != null && !borrows.isEmpty()) {
%>
<h2>📖 借阅记录</h2>
<table>
    <tr>
        <th>ID</th><th>用户</th><th>图书</th><th>借阅时间</th>
        <th>应还时间</th><th>实际归还</th><th>状态</th><th>续借次数</th><th>操作</th>
    </tr>
    <%
        for (Borrow borrow : borrows) {
            String status = borrow.getStatus();
            // 检查是否逾期
            if ("借阅中".equals(status) && new java.util.Date().after(borrow.getDueTime())) {
                status = "已逾期";
            }
    %>
    <tr>
        <td><%= borrow.getId() %></td>
        <td><%= borrow.getUserName() %></td>
        <td><%= borrow.getBookTitle() %></td>
        <td>
            <% if (borrow.getBorrowTime() != null) { %>
            <%= sdf2.format(borrow.getBorrowTime()) %>
            <% } else { %>
            -
            <% } %>
        </td>
        <td>
            <% if (borrow.getDueTime() != null) { %>
            <%= sdf2.format(borrow.getDueTime()) %>
            <% } else { %>
            -
            <% } %>
        </td>
        <td>
            <% if (borrow.getReturnTime() != null) { %>
            <%= sdf2.format(borrow.getReturnTime()) %>
            <% } else { %>
            -
            <% } %>
        </td>
        <td><span class="status status-<%= status %>"><%= status %></span></td>
        <td><%= borrow.getRenewCount() %>/3</td>
        <td>
            <%
                if ("借阅中".equals(borrow.getStatus()) || "已逾期".equals(borrow.getStatus())) {
            %>
            <a class="btn btn-return" href="${pageContext.request.contextPath}/admin?action=forceReturn&id=<%= borrow.getId() %>"
               onclick="return confirm('确认强制归还？')">强制归还</a>
            <%
                }
            %>
        </td>
    </tr>
    <%
        }
    %>
</table>
<%
} else if ((reservations == null || reservations.isEmpty()) && (borrows == null || borrows.isEmpty())) {
%>
<p style="color: #666; text-align: center; padding: 20px;">暂无相关记录</p>
<%
    }
%>
</body>
</html>