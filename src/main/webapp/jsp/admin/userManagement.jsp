<%@ page import="com.library.entity.User" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page isELIgnored="false" %>
<html>
<head>
    <title>用户管理</title>
    <style>
        body { font-family: Arial; margin: 20px; background: white; color: #333; }
        h1 { color: #4CAF50; border-bottom: 2px solid #4CAF50; padding-bottom: 10px; }
        table { width: 100%; border-collapse: collapse; margin: 20px 0; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background: #f8f9fa; color: #4CAF50; }
        .search-box { margin: 20px 0; padding: 15px; background: #f8f9fa; border-radius: 5px; border: 1px solid #ddd; }
        .menu { margin: 20px 0; }
        .menu a { margin-right: 15px; color: #4CAF50; text-decoration: none; }
        .btn { padding: 6px 12px; text-decoration: none; border-radius: 4px; margin: 2px; font-size: 12px; display: inline-block; }
        .btn-view { background: #2196F3; color: white; }
        .btn-edit { background: #4CAF50; color: white; }
        .btn-reset { background: #FF9800; color: white; }
        .btn-delete { background: #f44336; color: white; }
        .btn-add { background: #4CAF50; color: white; padding: 8px 16px; }
        tr:hover { background-color: #f5f5f5; }
        .action-buttons { display: flex; gap: 5px; flex-wrap: wrap; }
        .msg-success { background: #dff0d8; color: #3c763d; padding: 10px; border-radius: 4px; margin: 10px 0; }
        .msg-error { background: #f2dede; color: #a94442; padding: 10px; border-radius: 4px; margin: 10px 0; }
    </style>
</head>
<body>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null || !"admin".equals(currentUser.getRole())) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }

    String msg = request.getParameter("msg");
    String error = request.getParameter("error");
%>

<% if (msg != null) { %>
<div class="msg-success">
    ✅ <%= msg %>
</div>
<% } %>

<% if (error != null) { %>
<div class="msg-error">
    ❌ <%= error %>
</div>
<% } %>

<h1>👥 用户管理</h1>

<div class="menu">
    <a href="${pageContext.request.contextPath}/admin">← 返回管理员面板</a>
    <a class="btn btn-add" href="${pageContext.request.contextPath}/admin?action=addUser">➕ 添加用户</a>
</div>

<div class="search-box">
    <form method="get" action="${pageContext.request.contextPath}/admin">
        <input type="hidden" name="action" value="users">
        <input type="text" name="search" placeholder="输入用户名搜索..."
               value="<%= request.getParameter("search") != null ? request.getParameter("search") : "" %>"
               style="padding: 8px; width: 300px; border: 1px solid #ddd; border-radius: 4px;">
        <button type="submit" style="padding: 8px 16px; background: #4CAF50; color: white; border: none; border-radius: 4px; margin-left: 10px;">搜索</button>
        <% if (request.getParameter("search") != null && !request.getParameter("search").isEmpty()) { %>
        <a href="${pageContext.request.contextPath}/admin?action=users"
           style="margin-left: 10px; color: #666; text-decoration: none;">清除搜索</a>
        <% } %>
    </form>
</div>

<%
    List<User> users = (List<User>) request.getAttribute("users");
    String searchKeyword = (String) request.getAttribute("searchKeyword");

    if (users == null || users.isEmpty()) {
%>
<div style="text-align: center; padding: 40px; color: #666;">
    <% if (searchKeyword != null) { %>
    <h3>🔍 未找到与 "<%= searchKeyword %>" 相关的用户</h3>
    <% } else { %>
    <h3>📝 暂无用户记录</h3>
    <p><a href="${pageContext.request.contextPath}/admin?action=addUser">点击添加第一个用户</a></p>
    <% } %>
</div>
<%
} else {
    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
%>
<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>用户名</th>
        <th>角色</th>
        <th>总借阅数</th>
        <th>当前在借</th>
        <th>余额</th>
        <th>最后登录</th>
        <th>操作</th>
    </tr>
    </thead>
    <tbody>
    <%
        for (User user : users) {
            String lastLogin = "-";
            if (user.getLastLoginTime() != null) {
                lastLogin = sdf.format(user.getLastLoginTime());
            }
    %>
    <tr>
        <td><%= user.getId() %></td>
        <td><strong><%= user.getUsername() %></strong></td>
        <td>
            <span style="padding: 2px 6px; border-radius: 3px;
                    background: <%= "admin".equals(user.getRole()) ? "#f44336" : "#4CAF50" %>;
                    color: white; font-size: 12px;">
                <%= user.getRole() %>
            </span>
        </td>
        <td><%= user.getTotalBorrows() %> 次</td>
        <td><%= user.getCurrentBorrows() %> 本</td>
        <td><strong>¥<%= String.format("%.2f", user.getBalance()) %></strong></td>
        <td><%= lastLogin %></td>
        <td>
            <div class="action-buttons">
                <!-- 查看详情按钮 -->
                <a class="btn btn-view" href="javascript:void(0)"
                   onclick="showUserDetail(<%= user.getId() %>)">查看</a>

                <!-- 重置密码按钮（所有用户都可重置） -->
                <a class="btn btn-reset" href="javascript:void(0)"
                   onclick="resetPassword(<%= user.getId() %>, '<%= user.getUsername() %>')">重置密码</a>

                <!-- 删除按钮（非管理员用户） -->
                <% if (!"admin".equals(user.getRole())) { %>
                <a class="btn btn-delete" href="javascript:void(0)"
                   onclick="deleteUser(<%= user.getId() %>, '<%= user.getUsername() %>')">删除</a>
                <% } else { %>
                <span style="color: #999; font-size: 12px;">系统管理员</span>
                <% } %>
            </div>
        </td>
    </tr>
    <%
        }
    %>
    </tbody>
</table>

<div style="margin-top: 20px; color: #666; text-align: center;">
    共找到 <%= users.size() %> 个用户
</div>
<%
    }
%>

<script>
    function showUserDetail(userId) {
        window.location.href = '${pageContext.request.contextPath}/admin?action=userDetail&id=' + userId;
    }

    function resetPassword(userId, username) {
        if (confirm('确定要重置用户 ' + username + ' 的密码吗？\n新密码将设置为：123456')) {
            window.location.href = '${pageContext.request.contextPath}/admin?action=resetPassword&id=' + userId;
        }
    }

    function deleteUser(userId, username) {
        if (confirm('确定要删除用户 ' + username + ' 吗？\n⚠️ 此操作不可恢复！')) {
            window.location.href = '${pageContext.request.contextPath}/admin?action=deleteUser&id=' + userId;
        }
    }
</script>
</body>
</html>