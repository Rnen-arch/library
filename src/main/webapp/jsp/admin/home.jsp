<%@ page import="com.library.entity.User" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>管理员面板</title>
    <style>
        body { font-family: Arial; margin: 20px; background: white; color: #333; }
        .header { background: #4CAF50; color: white; padding: 20px; border-radius: 5px; margin-bottom: 20px; }
        .menu-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin: 30px 0; }
        .menu-card { background: white; border: 2px solid #4CAF50; border-radius: 8px; padding: 30px; text-align: center; text-decoration: none; color: #4CAF50; transition: all 0.3s; font-size: 18px; font-weight: bold; }
        .menu-card:hover { background: #4CAF50; color: white; transform: translateY(-5px); }
        .menu-icon { font-size: 40px; margin-bottom: 15px; }
        .stats-box { background: #f8f9fa; border: 1px solid #ddd; border-radius: 5px; padding: 20px; margin-top: 30px; }
        .stats-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 15px; margin: 20px 0; }
        .stat-item { background: white; border: 1px solid #4CAF50; border-radius: 5px; padding: 15px; text-align: center; }
        .stat-value { font-size: 24px; font-weight: bold; color: #4CAF50; }
        .stat-label { color: #666; font-size: 14px; }
    </style>
</head>
<body>
<%
    User currentUser = (User) session.getAttribute("user");
%>

<div class="header">
    <h1 style="margin: 0;">📊 管理员面板</h1>
    <p style="margin: 5px 0;">欢迎，管理员 <%= currentUser != null ? currentUser.getUsername() : "" %></p>
    <p><a href="${pageContext.request.contextPath}/book" style="color: white;">返回图书列表</a> |
        <a href="${pageContext.request.contextPath}/logout" style="color: white;">退出登录</a></p>
</div>

<div class="menu-grid">
    <a href="${pageContext.request.contextPath}/admin?action=users" class="menu-card">
        <div class="menu-icon">👥</div><div>用户管理</div>
    </a>
    <a href="${pageContext.request.contextPath}/admin?action=borrows" class="menu-card">
        <div class="menu-icon">📊</div><div>借阅管理</div>
    </a>
    <a href="${pageContext.request.contextPath}/admin?action=books" class="menu-card">
        <div class="menu-icon">📚</div><div>图书管理</div>
    </a>
</div>

<div class="stats-box">
    <h2 style="color: #4CAF50; border-bottom: 2px solid #4CAF50; padding-bottom: 10px;">📈 系统数据统计</h2>

    <div class="stats-grid">
        <div class="stat-item"><div class="stat-value">${totalUsers}</div><div class="stat-label">总用户数</div></div>
        <div class="stat-item"><div class="stat-value">${totalBooks}</div><div class="stat-label">总图书数</div></div>
        <div class="stat-item"><div class="stat-value">${activeBorrows}</div><div class="stat-label">在借图书</div></div>
        <div class="stat-item"><div class="stat-value">${todayBorrows}</div><div class="stat-label">今日借阅</div></div>
        <div class="stat-item"><div class="stat-value">${overdueCount}</div><div class="stat-label">逾期记录</div></div>
        <div class="stat-item"><div class="stat-value">${reservedBooks}</div><div class="stat-label">预约中</div></div>
        <div class="stat-item"><div class="stat-value">¥${totalIncome}</div><div class="stat-label">总收入</div></div>
    </div>
</div>
</body>
</html>