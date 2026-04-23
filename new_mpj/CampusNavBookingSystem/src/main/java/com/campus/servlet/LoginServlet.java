package com.campus.servlet;

import com.campus.model.User;
import com.campus.service.AuthService;
import com.campus.service.MailService;
import com.campus.service.VerificationCodeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class LoginServlet extends HttpServlet {
    private final AuthService authService = new AuthService();
    private final VerificationCodeService verificationCodeService = new VerificationCodeService();
    private final MailService mailService = new MailService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        prepareCaptcha(request.getSession());
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            HttpSession session = request.getSession();
            String action = request.getParameter("action");

            if ("verify".equals(action)) {
                verifySecondPhase(request, response, session);
                return;
            }

            if (!verificationCodeService.matches((String) session.getAttribute("loginCaptchaAnswer"), request.getParameter("captcha"))) {
                request.setAttribute("error", "Captcha verification failed. Please try again.");
                prepareCaptcha(session);
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            User user = authService.login(request.getParameter("username"), request.getParameter("password"));
            if (user == null) {
                request.setAttribute("error", "Invalid username or password.");
                prepareCaptcha(session);
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            String code = verificationCodeService.generateCode();
            session.setAttribute("pendingLoginUser", user);
            session.setAttribute("loginVerificationCode", code);
            boolean mailSent = mailService.sendVerificationCode(user.getEmail(), code, "Login");
            request.setAttribute("phase", "verify");
            request.setAttribute("success", mailSent
                    ? "Credentials accepted. A verification code was sent to " + user.getEmail() + "."
                    : "Credentials accepted. SMTP is not configured, so the verification code was printed in the Tomcat log.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        } catch (Exception e) {
            throw new ServletException("Login failed", e);
        }
    }

    private void verifySecondPhase(HttpServletRequest request, HttpServletResponse response, HttpSession session) throws IOException, ServletException {
        User pendingUser = (User) session.getAttribute("pendingLoginUser");
        if (pendingUser == null) {
            request.setAttribute("error", "Login verification expired. Please sign in again.");
            prepareCaptcha(session);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        if (!verificationCodeService.matches((String) session.getAttribute("loginVerificationCode"), request.getParameter("verificationCode"))) {
            request.setAttribute("phase", "verify");
            request.setAttribute("error", "Invalid verification code.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        session.removeAttribute("pendingLoginUser");
        session.removeAttribute("loginVerificationCode");
        session.removeAttribute("loginCaptchaAnswer");
        session.removeAttribute("loginCaptchaQuestion");
        session.setAttribute("user", pendingUser);
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }

    private void prepareCaptcha(HttpSession session) {
        VerificationCodeService.CaptchaChallenge captcha = verificationCodeService.generateCaptcha();
        session.setAttribute("loginCaptchaQuestion", captcha.getQuestion());
        session.setAttribute("loginCaptchaAnswer", captcha.getAnswer());
    }
}
