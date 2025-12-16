<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>用户注册</title>
    <style>
        body { font-family: Arial; max-width: 400px; margin: 50px auto; padding: 20px; }
        h2 { text-align: center; color: #333; }
        form { background: #f9f9f9; padding: 20px; border-radius: 5px; }
        input { width: 100%; padding: 8px; margin: 8px 0; border: 1px solid #ddd; }
        button { width: 100%; padding: 10px; background: #4CAF50; color: white; border: none; }
        button:hover { background: #45a049; }
        .error { color: red; margin: 10px 0; }
    </style>
</head>
<body>
<h2>用户注册</h2>

<% String error = (String) request.getAttribute("error"); %>
<% if (error != null) { %>
<div class="error"><%= error %></div>
<% } %>

<form action="${pageContext.request.contextPath}/register" method="post">
    <div>
        <label>用户名:</label>
        <input type="text" name="username" required>
    </div>
    <div>
        <label>密码:</label>
        <input type="password" name="password" required>
    </div>
    <div>
        <label>确认密码:</label>
        <input type="password" name="confirm" required>
    </div>
    <button type="submit">注册</button>
</form>

<p style="text-align: center; margin-top: 20px;">
    已有账号？<a href="login.jsp">立即登录</a>
</p>
</body>
</html>