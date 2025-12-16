<%@ page import="com.library.entity.User" %>
<%@ page import="com.library.entity.Borrow" %>
<%@ page import="com.library.entity.Reservation" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Date" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    List<Borrow> borrows = (List<Borrow>) request.getAttribute("borrows");
    List<Reservation> reservations = (List<Reservation>) request.getAttribute("reservations");
    Double balance = (Double) request.getAttribute("balance");
    if (balance == null) {
        balance = 0.0;
    }

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
    Date now = new Date();
%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>我的借阅与预约</title>
    <style>
        body {
            font-family: Arial;
            margin: 20px;
            background-color: #f5f5f5;
        }
        .header {
            background: #4CAF50;
            color: white;
            padding: 15px;
            margin-bottom: 20px;
            border-radius: 5px;
        }
        .header h2 {
            margin: 0 0 10px 0;
        }
        .header a {
            color: white;
            text-decoration: none;
            margin-right: 15px;
        }
        .header a:hover {
            text-decoration: underline;
        }
        .balance-info {
            background: white;
            padding: 15px;
            margin-bottom: 20px;
            border: 1px solid #ddd;
            border-radius: 5px;
        }
        .balance-amount {
            color: #4CAF50;
            font-weight: bold;
            font-size: 18px;
        }
        .btn {
            display: inline-block;
            padding: 8px 16px;
            background: #4CAF50;
            color: white;
            text-decoration: none;
            border-radius: 4px;
            margin-right: 10px;
            border: none;
            cursor: pointer;
        }
        .btn:hover {
            background: #45a049;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 20px;
            background: white;
            border: 1px solid #ddd;
        }
        th, td {
            border: 1px solid #ddd;
            padding: 8px;
            text-align: left;
        }
        th {
            background-color: #f2f2f2;
            font-weight: bold;
        }
        tr:hover {
            background-color: #f5f5f5;
        }
        .section-title {
            color: #333;
            margin: 30px 0 10px 0;
            padding-bottom: 5px;
            border-bottom: 2px solid #4CAF50;
        }
        .status-borrowing {
            color: green;
            font-weight: bold;
        }
        .status-overdue {
            color: red;
            font-weight: bold;
        }
        .status-returned {
            color: #666;
        }
        .status-reserving {
            color: #ff9800;
            font-weight: bold;
        }
        .action-btn {
            padding: 4px 8px;
            margin: 0 2px;
            border-radius: 3px;
            text-decoration: none;
            font-size: 12px;
            color: white;
        }
        .renew-btn {
            background: #ff9800;
        }
        .renew-btn:hover {
            background: #e68900;
        }
        .return-btn {
            background: #4CAF50;
        }
        .return-btn:hover {
            background: #45a049;
        }
        .cancel-btn {
            background: #f44336;
        }
        .cancel-btn:hover {
            background: #da190b;
        }
        .lost-btn {
            background: #7b1fa2;
        }
        .lost-btn:hover {
            background: #6a1b9a;
        }
        .empty-message {
            text-align: center;
            padding: 40px;
            color: #666;
        }
        .modal {
            display: none;
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background: rgba(0,0,0,0.5);
        }
        .modal-content {
            background: white;
            width: 400px;
            margin: 100px auto;
            padding: 20px;
            border-radius: 5px;
        }
        .form-control {
            width: 100%;
            padding: 8px;
            border: 1px solid #ddd;
            border-radius: 4px;
            margin: 5px 0;
        }
    </style>
</head>
<body>
<div class="container">
    <!-- 头部 -->
    <div class="header">
        <h2>我的借阅与预约</h2>
        <p>
            欢迎，<%= user.getUsername() %> | 角色：<%= user.getRole() %> |
            <a href="${pageContext.request.contextPath}/book">浏览图书</a> |
            <a href="${pageContext.request.contextPath}/logout">退出登录</a>
        </p>
    </div>

    <!-- 余额信息 -->
    <div class="balance-info">
        <strong>当前余额：</strong>
        <span class="balance-amount"><%= String.format("%.2f元", balance) %></span>
        <div style="margin-top: 10px;">
            <a href="${pageContext.request.contextPath}/book" class="btn">继续借书</a>
            <button onclick="showRecharge()" class="btn">充值</button>
        </div>
    </div>

    <!-- 借阅记录 -->
    <h3 class="section-title">我的借阅记录</h3>
    <table>
        <thead>
        <tr>
            <th>书名</th>
            <th>借阅时间</th>
            <th>应还时间</th>
            <th>实际归还</th>
            <th>状态</th>
            <th>续借次数</th>
            <th>押金</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <%
            if (borrows != null && !borrows.isEmpty()) {
                for (Borrow borrow : borrows) {
                    String status = borrow.getStatus();
                    if ("借阅中".equals(status) && now.after(borrow.getDueTime())) {
                        status = "已逾期";
                    }
                    boolean isOverdue = "已逾期".equals(status);
                    boolean canRenew = "借阅中".equals(status) && !isOverdue && borrow.getRenewCount() < 3;
        %>
        <tr>
            <td><%= borrow.getBookTitle() %></td>
            <td><%= sdf.format(borrow.getBorrowTime()) %></td>
            <td>
                <%= sdf.format(borrow.getDueTime()) %>
                <% if (isOverdue) { %>
                <span style="color: red;">(已逾期)</span>
                <% } %>
            </td>
            <td>
                <% if (borrow.getReturnTime() != null) { %>
                <%= sdf.format(borrow.getReturnTime()) %>
                <% } else { %>
                -
                <% } %>
            </td>
            <td>
                    <span class="status-<%=
                        status.equals("借阅中") ? "borrowing" :
                        status.equals("已逾期") ? "overdue" :
                        status.equals("已归还") ? "returned" : "returned" %>">
                        <%= status %>
                    </span>
            </td>
            <td><%= borrow.getRenewCount() %>/3</td>
            <td><%= String.format("%.2f元", borrow.getDeposit()) %></td>
            <td>
                <% if ("借阅中".equals(status) || "已逾期".equals(status)) { %>
                <% if (canRenew) { %>
                <a href="borrow?action=renew&id=<%= borrow.getId() %>"
                   class="action-btn renew-btn"
                   onclick="return confirm('续借需支付3元，确认续借？')">续借</a>
                <% } %>
                <a href="borrow?action=return&id=<%= borrow.getId() %>"
                   class="action-btn return-btn"
                   onclick="return confirm('确认归还？')">归还</a>
                <a href="borrow?action=lost&id=<%= borrow.getId() %>"
                   class="action-btn lost-btn"
                   onclick="return confirm('确认丢失？需赔偿<%= borrow.getDeposit()*5 %>元！')">丢失</a>
                <% } else { %>
                <span style="color: #999;">-</span>
                <% } %>
            </td>
        </tr>
        <%
            }
        } else {
        %>
        <tr>
            <td colspan="8" class="empty-message">暂无借阅记录</td>
        </tr>
        <% } %>
        </tbody>
    </table>

    <!-- 预约记录 -->
    <h3 class="section-title">我的预约记录</h3>
    <table>
        <thead>
        <tr>
            <th>书名</th>
            <th>预约时间</th>
            <th>状态</th>
            <th>押金</th>
            <th>操作</th>
        </tr>
        </thead>
        <tbody>
        <%
            if (reservations != null && !reservations.isEmpty()) {
                for (Reservation reserve : reservations) {
        %>
        <tr>
            <td><%= reserve.getBookTitle() != null ? reserve.getBookTitle() : "" %></td>
            <td>
                <% if (reserve.getReserve_time() != null) { %>
                <%= sdf.format(reserve.getReserve_time()) %>
                <% } else { %>
                -
                <% } %>
            </td>
            <td>
                    <span class="status-reserving">
                        <%= reserve.getStatus() != null ? reserve.getStatus() : "预约中" %>
                    </span>
            </td>
            <td><%= String.format("%.2f元", reserve.getDeposit()) %></td>
            <td>
                <a href="userReservation?action=cancel&id=<%= reserve.getId() %>"
                   onclick="return confirm('确定取消预约《<%= reserve.getBookTitle() != null ? reserve.getBookTitle() : "" %>》吗？')"
                   class="action-btn cancel-btn">取消预约</a>
            </td>
        </tr>
        <%
            }
        } else {
        %>
        <tr>
            <td colspan="5" class="empty-message">暂无预约记录</td>
        </tr>
        <% } %>
        </tbody>
    </table>
</div>
<!-- 充值模态框 -->
<div id="rechargeModal" class="modal">
    <div class="modal-content">
        <div class="modal-header">
            <h3>账户充值</h3>
            <button class="close-btn" onclick="hideRecharge()" style="position: absolute; top: 10px; right: 10px; background: none; border: none; font-size: 20px; cursor: pointer; color: #666;">×</button>
        </div>
        <form action="borrow" method="post" onsubmit="return validateRecharge()">
            <input type="hidden" name="action" value="recharge">
            <div class="form-group">
                <label for="amount">充值金额（元）</label>
                <input type="number" id="amount" name="amount" class="form-control"
                       placeholder="输入充值金额" min="1" step="0.01" required>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn" onclick="hideRecharge()">取消</button>
                <button type="submit" class="btn">确认充值</button>
            </div>
        </form>
    </div>
</div>

<script>
    // 充值模态框控制
    function showRecharge() {
        document.getElementById('rechargeModal').style.display = 'block';
    }

    function hideRecharge() {
        document.getElementById('rechargeModal').style.display = 'none';
        document.getElementById('amount').value = '';
    }

    function validateRecharge() {
        const amount = document.getElementById('amount').value;
        if (!amount || amount <= 0) {
            alert('请输入有效的充值金额');
            return false;
        }
        return true;
    }

    // 点击模态框外区域关闭
    document.getElementById('rechargeModal').addEventListener('click', function(e) {
        if (e.target.id === 'rechargeModal') {
            hideRecharge();
        }
    });

    // 键盘ESC关闭
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape') {
            hideRecharge();
        }
    });
</script>
</body>
</html>