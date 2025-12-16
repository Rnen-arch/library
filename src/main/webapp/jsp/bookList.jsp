<%@ page import="com.library.entity.User" %>
<%@ page import="com.library.entity.Book" %>
<%@ page import="java.util.List" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>图书列表</title>
    <style>
        body { font-family: Arial; margin: 20px; }
        table { width: 100%; border-collapse: collapse; margin-top: 20px; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
        th { background-color: #f2f2f2; }
        tr:hover { background-color: #f5f5f5; }
        .header { background: #4CAF50; color: white; padding: 10px; }
        .search-form { margin: 20px 0; }
        .search-form input, .search-form select { padding: 8px; }
        .available { color: green; font-weight: bold; }
        .unavailable { color: red; }
    </style>
</head>
<body>
<div class="header">
    <h2>图书借阅系统 - 图书列表</h2>


    <%-- 显示当前用户信息 --%>
    <%
        User user = (User) session.getAttribute("user");
        if (user != null) {

    %>
    <p>欢迎，<%= user.getUsername() %> |
        角色：<%= user.getRole() %> |
        <a href="${pageContext.request.contextPath}/borrow?action=list">我的借阅</a>
        <a href="${pageContext.request.contextPath}/logout">退出登录</a>
    </p>
    <% } %>
</div>

<%-- 搜索表单 --%>
<div class="search-form">
    <form action="${pageContext.request.contextPath}/book" method="get">
        <input type="hidden" name="action" value="search">
        <input type="text" name="keyword" placeholder="输入搜索关键词">
        <select name="type">
            <option value="title">按书名</option>
            <option value="author">按作者</option>
            <option value="category">按分类</option>
        </select>
        <button type="submit">搜索</button>
        <a href="${pageContext.request.contextPath}/book">显示全部</a>
    </form>
</div>

<%-- 图书表格 --%>
<table>
    <tr>
        <th>ID</th>
        <th>书名</th>
        <th>作者</th>
        <th>分类</th>
        <th>状态</th>
        <th>操作</th>
    </tr>

    <%
        List<Book> books = (List<Book>) request.getAttribute("books");
        if (books != null && !books.isEmpty()) {
            for (Book book : books) {
    %>
    <tr>
        <td><%= book.getId() %></td>
        <td><%= book.getTitle() %></td>
        <td><%= book.getAuthor() %></td>
        <td><%= book.getCategory() %></td>
        <td>
            <% if (book.getAvailable() > 0) { %>
            <span class="available">可借 (<%= book.getAvailable() %>)</span>
            <% } else { %>
            <span class="unavailable">已借完</span>
            <% } %>
        </td>
        <td>
            <% if (book.getAvailable() > 0 && user != null) { %>
            <a href="borrow?action=borrow&bookId=<%= book.getId() %>"
               class="action-btn borrow-btn"
               onclick="return confirm('确定要借阅《<%= book.getTitle() %>》吗？')">借阅</a>
            <% } else if (book.getAvailable() == 0 && user != null) { %>
            <a href="borrow?action=reserve&bookId=<%= book.getId() %>"
               class="action-btn reserve-btn"
               onclick="return confirm('确定要预约《<%= book.getTitle() %>》吗？')">预约</a>
            <% } %>
        </td>
    </tr>
    <%
        }
    } else {
    %>
    <tr><td colspan="6" style="text-align: center;">暂无图书数据</td></tr>
    <% } %>
</table>
</body>
</html>