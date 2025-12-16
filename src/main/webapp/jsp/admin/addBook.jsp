<%@ page import="com.library.entity.User" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>添加图书</title>
    <style>
        body { font-family: Arial; margin: 20px; background: white; color: #333; }
        h1 { color: #4CAF50; border-bottom: 2px solid #4CAF50; padding-bottom: 10px; }
        form { max-width: 500px; background: #f8f9fa; padding: 20px; border-radius: 5px; border: 1px solid #ddd; }
        label { display: block; margin: 10px 0 5px; color: #333; }
        input, select { width: 100%; padding: 8px; margin: 5px 0 15px; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }
        button { padding: 10px 20px; background: #4CAF50; color: white; border: none; border-radius: 4px; cursor: pointer; margin-right: 10px; }
        .button-group { margin-top: 20px; }
        .menu { margin-bottom: 20px; }
        .menu a { color: #4CAF50; text-decoration: none; }
    </style>
</head>
<body>
<%
    User user = (User) session.getAttribute("user");
    if (user == null || !"admin".equals(user.getRole())) {
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }
%>

<div class="menu">
    <a href="${pageContext.request.contextPath}/admin?action=books">← 返回图书管理</a>
</div>

<h1>➕ 添加新图书</h1>

<!-- 修改这里的表单action -->
<form action="${pageContext.request.contextPath}/admin" method="post">
    <input type="hidden" name="action" value="addBook">

    <div>
        <label>书名:</label>
        <input type="text" name="title" required>
    </div>
    <div>
        <label>作者:</label>
        <input type="text" name="author" required>
    </div>
    <div>
        <label>分类:</label>
        <select name="category" required>
            <option value="">请选择分类</option>
            <option value="计算机">计算机</option>
            <option value="文学">文学</option>
            <option value="科幻">科幻</option>
            <option value="历史">历史</option>
            <option value="科学">科学</option>
            <option value="经济">经济</option>
            <option value="哲学">哲学</option>
            <option value="艺术">艺术</option>
            <option value="教育">教育</option>
            <option value="其他">其他</option>
        </select>
    </div>
    <div>
        <label>可借数量:</label>
        <input type="number" name="available" value="1" min="0" required>
    </div>
    <div>
        <label>押金:</label>
        <input type="number" name="deposit" value="10.00" min="0" step="0.01" required>
    </div>
    <div class="button-group">
        <button type="submit">添加图书</button>
        <button type="button" onclick="window.location.href='${pageContext.request.contextPath}/admin?action=books'">取消</button>
    </div>
</form>
</body>
</html>