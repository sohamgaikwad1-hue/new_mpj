<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String phase = (String) request.getAttribute("phase");
    boolean verifyPhase = "verify".equals(phase);
%>
<!DOCTYPE html>
<html>
<head>
    <title>Login | Intelligent Campus</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/assets/css/style.css">
</head>
<body class="login-page">
<main class="login-shell">
    <section class="login-info">
        <div class="orb orb-one"></div>
        <div class="orb orb-two"></div>
        <p class="eyebrow">MPJ Mini Project</p>
        <h1>Intelligent Campus Navigation & Facility Booking System</h1>
        <p>Search campus facilities, book rooms, and resolve scheduling conflicts using Java multithreading and priority scheduling.</p>
        <div class="hero-metrics">
            <div><strong>4</strong><span>Priority Levels</span></div>
            <div><strong>24/7</strong><span>Facility Search</span></div>
            <div><strong>Live</strong><span>Conflict Check</span></div>
        </div>
        <div class="priority-strip">
            <span>Examination</span>
            <span>Faculty Lecture</span>
            <span>Club Activity</span>
            <span>Student Practice</span>
        </div>
    </section>
    <section class="login-card glass-card">
        <div class="login-badge">Secure Access</div>
        <h2>Welcome back</h2>
        <p class="form-subtitle">Enter your credentials to open your role-based campus dashboard.</p>
        <% if (request.getAttribute("success") != null) { %>
            <div class="alert success"><%= request.getAttribute("success") %></div>
        <% } %>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert error"><%= request.getAttribute("error") %></div>
        <% } %>
        <% if (verifyPhase) { %>
            <form method="post" action="<%= request.getContextPath() %>/login">
                <input type="hidden" name="action" value="verify">
                <label>Email Verification Code</label>
                <input type="text" name="verificationCode" required placeholder="6-digit code">
                <button type="submit">Verify & Launch Dashboard</button>
            </form>
        <% } else { %>
            <form method="post" action="<%= request.getContextPath() %>/login">
                <label>Username</label>
                <input type="text" name="username" required placeholder="admin / faculty / student">
                <label>Password</label>
                <input type="password" name="password" required placeholder="admin123 / faculty123 / student123">
                <label>Captcha</label>
                <div class="captcha-row">
                    <img src="<%= request.getContextPath() %>/captcha-image?ts=<%= System.currentTimeMillis() %>" alt="Captcha verification image">
                    <a class="captcha-refresh" href="<%= request.getContextPath() %>/login">Refresh</a>
                </div>
                <input type="text" name="captcha" required placeholder="Enter the text from the image">
                <button type="submit">Continue to Verification</button>
            </form>
            <a class="text-link" href="<%= request.getContextPath() %>/forgot-password">Forgot password?</a>
        <% } %>
        <div class="demo-box">
            <strong>Demo users</strong>
            <p>Admin: admin / admin123</p>
            <p>Faculty: faculty / faculty123</p>
            <p>Student: student / student123</p>
        </div>
    </section>
</main>
<script src="<%= request.getContextPath() %>/assets/js/app.js"></script>
</body>
</html>
