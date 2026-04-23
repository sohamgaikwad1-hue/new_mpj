<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    boolean codeSent = Boolean.TRUE.equals(request.getAttribute("codeSent"));
%>
<!DOCTYPE html>
<html>
<head>
    <title>Forgot Password | Intelligent Campus</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body class="login-page">
<main class="login-shell single-card-shell">
    <section class="login-card glass-card">
        <div class="login-badge">Password Recovery</div>
        <h2>Reset Password</h2>
        <p class="form-subtitle">Enter your email, verify the code, and create a new password.</p>
        <% if (request.getAttribute("success") != null) { %>
            <div class="alert success"><%= request.getAttribute("success") %></div>
        <% } %>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert error"><%= request.getAttribute("error") %></div>
        <% } %>
        <% if (!codeSent) { %>
            <form method="post" action="<%= request.getContextPath() %>/forgot-password">
                <input type="hidden" name="action" value="send">
                <label>Email</label>
                <input type="email" name="email" required placeholder="admin@campus.local">
                <button type="submit">Send Verification Code</button>
            </form>
        <% } else { %>
            <form method="post" action="<%= request.getContextPath() %>/forgot-password">
                <input type="hidden" name="action" value="verify">
                <label>Verification Code</label>
                <input type="text" name="verificationCode" required placeholder="6-digit code">
                <label>New Password</label>
                <input type="password" name="newPassword" required>
                <label>Confirm New Password</label>
                <input type="password" name="confirmPassword" required>
                <button type="submit">Change Password</button>
            </form>
        <% } %>
        <a class="text-link" href="<%= request.getContextPath() %>/login">Back to login</a>
    </section>
</main>
</body>
</html>
