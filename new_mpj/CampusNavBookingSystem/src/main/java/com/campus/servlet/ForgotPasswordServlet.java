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

public class ForgotPasswordServlet extends HttpServlet {
    private final AuthService authService = new AuthService();
    private final MailService mailService = new MailService();
    private final VerificationCodeService verificationCodeService = new VerificationCodeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        HttpSession session = request.getSession();

        if ("verify".equals(action)) {
            verifyAndReset(request, response, session);
            return;
        }

        User user = authService.findByEmail(request.getParameter("email"));
        if (user == null) {
            request.setAttribute("error", "No account was found for that email address.");
            request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
            return;
        }

        String code = verificationCodeService.generateCode();
        session.setAttribute("resetEmail", user.getEmail());
        session.setAttribute("resetVerificationCode", code);
        boolean mailSent = mailService.sendVerificationCode(user.getEmail(), code, "Password reset");
        request.setAttribute("codeSent", true);
        request.setAttribute("success", mailSent
                ? "A verification code was sent to " + user.getEmail() + "."
                : "SMTP is not configured, so the reset code was printed in the Tomcat log instead of an inbox.");
        request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
    }

    private void verifyAndReset(HttpServletRequest request, HttpServletResponse response, HttpSession session) throws ServletException, IOException {
        String resetEmail = (String) session.getAttribute("resetEmail");
        if (resetEmail == null) {
            request.setAttribute("error", "Password reset expired. Please request a new code.");
            request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
            return;
        }

        if (!verificationCodeService.matches((String) session.getAttribute("resetVerificationCode"), request.getParameter("verificationCode"))) {
            request.setAttribute("codeSent", true);
            request.setAttribute("error", "Invalid verification code.");
            request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
            return;
        }

        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");
        if (newPassword == null || newPassword.isBlank() || !newPassword.equals(confirmPassword)) {
            request.setAttribute("codeSent", true);
            request.setAttribute("error", "Passwords do not match.");
            request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
            return;
        }

        authService.changePassword(resetEmail, newPassword);
        session.removeAttribute("resetEmail");
        session.removeAttribute("resetVerificationCode");
        VerificationCodeService.CaptchaChallenge captcha = verificationCodeService.generateCaptcha();
        session.setAttribute("loginCaptchaQuestion", captcha.getQuestion());
        session.setAttribute("loginCaptchaAnswer", captcha.getAnswer());
        request.setAttribute("success", "Password changed successfully. You can sign in with the new password.");
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }
}
