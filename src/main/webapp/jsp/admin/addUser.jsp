<%@ page import="com.library.entity.User" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
  <title>添加用户</title>
  <style>
    body { font-family: Arial,sans-serif; margin: 20px; background: white; color: #333; }
    h1 { color: #4CAF50; border-bottom: 2px solid #4CAF50; padding-bottom: 10px; }
    .form-container { max-width: 500px; margin: 20px 0; padding: 20px; border: 1px solid #ddd; border-radius: 5px; }
    .form-group { margin: 15px 0; }
    label { display: block; margin-bottom: 5px; font-weight: bold; }
    input, select { width: 100%; padding: 8px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }
    .btn { padding: 8px 16px; background: #4CAF50; color: white; border: none; border-radius: 4px; cursor: pointer; margin-right: 10px; }
    .btn-cancel { background: #6c757d; }
    .error { color: #f44336; margin-top: 5px; }
    .menu { margin: 20px 0; }
    .menu a { color: #4CAF50; text-decoration: none; }
  </style>
</head>
<body>
<%
  User currentUser = (User) session.getAttribute("user");
  if (currentUser == null || !"admin".equals(currentUser.getRole())) {
    response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
    return;
  }

  String error = request.getParameter("error");
  String msg = request.getParameter("msg");
%>

<h1>➕ 添加用户</h1>
<div class="menu">
  <a href="${pageContext.request.contextPath}/admin?action=users">← 返回用户管理</a>
</div>

<div class="form-container">
  <form method="post" action="${pageContext.request.contextPath}/admin">
    <input type="hidden" name="action" value="addUser">

    <div class="form-group">
      <label for="username">用户名 *</label>
      <input type="text" id="username" name="username" required
             placeholder="请输入用户名">
    </div>

    <div class="form-group">
      <label for="password">密码 *</label>
      <input type="password" id="password" name="password" required
             placeholder="请输入密码">
    </div>

    <div class="form-group">
      <label for="role">角色 *</label>
      <select id="role" name="role" required>
        <option value="user">普通用户</option>
        <option value="admin">管理员</option>
      </select>
    </div>

    <%-- 添加成功消息显示 --%>
    <% if (msg != null) { %>
    <div style="color: #4CAF50; margin: 15px 0; padding: 10px; background: #e8f5e9; border-radius: 4px; border-left: 4px solid #4CAF50;">
      <%= msg %>
      <div style="margin-top: 10px;">

      </div>
    </div>
    <% } %>

    <div class="form-group">
      <button type="submit" class="btn">添加用户</button>
      <a href="${pageContext.request.contextPath}/admin?action=users" class="btn btn-cancel">取消</a>
    </div>
  </form>
</div>
</body>
</html>