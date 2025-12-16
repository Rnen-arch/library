<%@ page import="com.library.entity.Book" %>
<%@ page import="com.library.entity.User" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>编辑图书</title>
    <style>
        body { font-family: Arial; margin: 20px; background: white; color: #333; }
        h1 { color: #4CAF50; border-bottom: 2px solid #4CAF50; padding-bottom: 10px; }
        form { max-width: 500px; background: #f8f9fa; padding: 20px; border-radius: 5px; border: 1px solid #ddd; }
        input, select { width: 100%; padding: 8px; margin: 8px 0; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box; }
        button { padding: 10px 20px; background: #4CAF50; color: white; border: none; border-radius: 4px; cursor: pointer; margin-right: 10px; }
        .menu { margin: 20px 0; }
        .menu a { margin-right: 15px; color: #4CAF50; text-decoration: none; }
        .button-group { margin-top: 20px; }
    </style>
</head>
<body>
<%
    User currentUser = (User) session.getAttribute("user");
    if (currentUser == null || !"admin".equals(currentUser.getRole())) {
        response.sendRedirect(request.getContextPath() + "/jsp/login.jsp");
        return;
    }

    Book book = (Book) request.getAttribute("book");
    if (book == null) {
        response.sendRedirect(request.getContextPath() + "/admin?action=books");
        return;
    }
%>

<h1>✏️ 编辑图书</h1>
<div class="menu">
    <a href="${pageContext.request.contextPath}/admin?action=books">← 返回图书管理</a>
</div>

<form action="${pageContext.request.contextPath}/admin" method="post">
    <input type="hidden" name="action" value="updateBook">
    <input type="hidden" name="id" value="<%= book.getId() %>">

    <div>
        <label>书名:</label>
        <input type="text" name="title" value="<%= book.getTitle() %>" required>
    </div>

    <div>
        <label>作者:</label>
        <input type="text" name="author" value="<%= book.getAuthor() %>" required>
    </div>

    <div>
        <label>分类:</label>
        <select name="category" required>
            <option value="">请选择分类</option>
            <option value="计算机" <%= "计算机".equals(book.getCategory()) ? "selected" : "" %>>计算机</option>
            <option value="文学" <%= "文学".equals(book.getCategory()) ? "selected" : "" %>>文学</option>
            <option value="科幻" <%= "科幻".equals(book.getCategory()) ? "selected" : "" %>>科幻</option>
            <option value="历史" <%= "历史".equals(book.getCategory()) ? "selected" : "" %>>历史</option>
            <option value="科学" <%= "科学".equals(book.getCategory()) ? "selected" : "" %>>科学</option>
            <option value="经济" <%= "经济".equals(book.getCategory()) ? "selected" : "" %>>经济</option>
            <option value="哲学" <%= "哲学".equals(book.getCategory()) ? "selected" : "" %>>哲学</option>
            <option value="艺术" <%= "艺术".equals(book.getCategory()) ? "selected" : "" %>>艺术</option>
            <option value="教育" <%= "教育".equals(book.getCategory()) ? "selected" : "" %>>教育</option>
            <option value="其他" <%= "其他".equals(book.getCategory()) ? "selected" : "" %>>其他</option>
        </select>
    </div>



    <div>
        <label>库存数量:</label>
        <input type="number" name="available" min="0" value="<%= book.getAvailable() %>" required>
    </div>

    <div>
        <label>押金:</label>
        <input type="number" name="deposit" min="0" step="0.01"
               value="<%= String.format("%.2f", book.getDeposit()) %>" required>
    </div>

    <div class="button-group">
        <button type="submit">保存修改</button>
        <button type="button" onclick="window.location.href='${pageContext.request.contextPath}/admin?action=books'">取消</button>
    </div>
</form>
</body>
</html>