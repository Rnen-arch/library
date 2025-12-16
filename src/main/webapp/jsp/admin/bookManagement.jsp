<%@ page import="com.library.entity.Book" %>
<%@ page import="java.util.List" %>
<%@ page import="com.library.entity.User" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>图书管理</title>
    <style>
        body { font-family: Arial; margin: 20px; background: white; color: #333; }
        h1 { color: #4CAF50; border-bottom: 2px solid #4CAF50; padding-bottom: 10px; }
        table { width: 100%; border-collapse: collapse; margin: 20px 0; }
        th, td { border: 1px solid #ddd; padding: 12px; text-align: left; }
        th { background: #f8f9fa; color: #4CAF50; }
        .btn { padding: 6px 12px; text-decoration: none; border-radius: 4px; margin: 0 5px; }
        .btn-edit { background: #4CAF50; color: white; }
        .btn-delete { background: #F44336; color: white; }
        .btn-add { background: #2196F3; color: white; padding: 10px 20px; font-size: 16px; }
        .search-box { margin: 20px 0; padding: 15px; background: #f8f9fa; border-radius: 5px; border: 1px solid #ddd; }
        .menu { margin: 20px 0; }
        .menu a { margin-right: 15px; color: #4CAF50; text-decoration: none; }
        tr:hover { background-color: #f5f5f5; }
        .deleting { background-color: #fff3cd !important; opacity: 0.6; }
        .deleted { display: none; }
        #notification {
            position: fixed;
            top: 20px;
            right: 20px;
            padding: 15px;
            border-radius: 5px;
            z-index: 1000;
            display: none;
        }
        .success { background: #dff0d8; color: #3c763d; border: 1px solid #d6e9c6; }
        .error { background: #f2dede; color: #a94442; border: 1px solid #ebccd1; }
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

<!-- 通知消息区域 -->
<div id="notification"></div>

<h1>📚 图书管理</h1>
<div class="menu">
    <a href="${pageContext.request.contextPath}/admin">← 返回管理员面板</a>
    <a href="${pageContext.request.contextPath}/admin?action=addBook" class="btn-add">➕ 添加新书</a>
</div>

<div class="search-box">
    <form method="get" action="${pageContext.request.contextPath}/admin">
        <input type="hidden" name="action" value="books">
        <input type="text" name="search" placeholder="按书名搜索..."
               value="${param.search}"
               style="padding: 8px; width: 300px; border: 1px solid #ddd; border-radius: 4px;">
        <button type="submit" style="padding: 8px 16px; background: #4CAF50; color: white; border: none; border-radius: 4px; margin-left: 10px;">搜索</button>
    </form>
</div>

<%
    List<Book> books = (List<Book>) request.getAttribute("books");
    if (books == null || books.isEmpty()) {
%>
<p>暂无图书记录</p>
<%
} else {
%>
<table id="bookTable">
    <tr>
        <th>ID</th><th>书名</th><th>作者</th><th>分类</th><th>库存</th><th>押金</th><th>操作</th>
    </tr>
    <%
        for (Book book : books) {
    %>
    <tr id="bookRow_<%= book.getId() %>">
        <td><%= book.getId() %></td>
        <td><%= book.getTitle() %></td>
        <td><%= book.getAuthor() %></td>
        <td><%= book.getCategory() %></td>
        <td><%= book.getAvailable() %>本</td>
        <td>¥<%= book.getDeposit() %></td>
        <td>
            <a class="btn btn-edit" href="${pageContext.request.contextPath}/admin?action=editBook&id=<%= book.getId() %>">编辑</a>
            <a class="btn btn-delete" href="javascript:void(0)"
               onclick="deleteBook(<%= book.getId() %>, '<%= book.getTitle().replace("'", "\\'") %>')">删除</a>
        </td>
    </tr>
    <%
        }
    %>
</table>
<%
    }
%>

<script>
    // 显示通知消息
    function showNotification(message, type) {
        var notification = document.getElementById('notification');
        notification.innerHTML = message;
        notification.className = type;
        notification.style.display = 'block';

        // 3秒后自动隐藏
        setTimeout(function() {
            notification.style.display = 'none';
        }, 3000);
    }

    // 删除图书函数
    function deleteBook(bookId, bookTitle) {
        if (!confirm('确定要删除图书《' + bookTitle + '》吗？此操作不可恢复！')) {
            return;
        }

        // 获取要删除的行
        var row = document.getElementById('bookRow_' + bookId);
        if (!row) {
            showNotification('找不到要删除的图书记录', 'error');
            return;
        }

        // 标记为删除中状态
        row.classList.add('deleting');

        // 创建AJAX请求
        var xhr = new XMLHttpRequest();
        xhr.open('POST', '${pageContext.request.contextPath}/admin?action=deleteBook', true);
        xhr.setRequestHeader('Content-Type', 'application/x-www-form-urlencoded');

        xhr.onreadystatechange = function() {
            if (xhr.readyState === 4) {
                if (xhr.status === 200) {
                    try {
                        var response = JSON.parse(xhr.responseText);
                        if (response.success) {
                            // 删除成功，从页面移除该行
                            row.style.transition = 'all 0.5s ease';
                            row.style.opacity = '0';
                            row.style.height = '0';
                            row.style.padding = '0';
                            row.style.border = 'none';

                            setTimeout(function() {
                                row.remove();
                                showNotification('图书《' + bookTitle + '》删除成功', 'success');
                            }, 500);

                        } else {
                            // 删除失败，恢复行状态
                            row.classList.remove('deleting');
                            showNotification('删除失败：' + response.message, 'error');
                        }
                    } catch (e) {
                        row.classList.remove('deleting');
                        showNotification('解析响应失败', 'error');
                    }
                } else {
                    // 网络错误
                    row.classList.remove('deleting');
                    showNotification('网络错误，请重试', 'error');
                }
            }
        };

        // 发送删除请求
        xhr.send('id=' + encodeURIComponent(bookId));
    }

    // 页面加载完成后添加事件监听
    document.addEventListener('DOMContentLoaded', function() {
        // 可以在这里添加其他初始化代码
    });
</script>
</body>
</html>