package com.campus.servlet;

import com.campus.service.VerificationCodeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.security.SecureRandom;

public class CaptchaServlet extends HttpServlet {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final VerificationCodeService verificationCodeService = new VerificationCodeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        String text = (String) session.getAttribute("loginCaptchaAnswer");
        if (text == null || text.isBlank()) {
            VerificationCodeService.CaptchaChallenge captcha = verificationCodeService.generateCaptcha();
            text = captcha.getAnswer();
            session.setAttribute("loginCaptchaQuestion", captcha.getQuestion());
            session.setAttribute("loginCaptchaAnswer", text);
        }

        BufferedImage image = new BufferedImage(190, 64, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(244, 247, 255));
        g.fillRect(0, 0, image.getWidth(), image.getHeight());

        for (int i = 0; i < 18; i++) {
            g.setColor(randomSoftColor());
            g.setStroke(new BasicStroke(1 + RANDOM.nextFloat() * 2));
            int y = RANDOM.nextInt(image.getHeight());
            g.drawLine(0, y, image.getWidth(), RANDOM.nextInt(image.getHeight()));
        }

        Font[] fonts = new Font[] {
                new Font("Arial", Font.BOLD, 32),
                new Font("Georgia", Font.BOLD, 32),
                new Font("Verdana", Font.BOLD, 30)
        };

        int x = 18;
        for (int i = 0; i < text.length(); i++) {
            AffineTransform original = g.getTransform();
            double angle = Math.toRadians(-18 + RANDOM.nextInt(37));
            int y = 42 + RANDOM.nextInt(10);
            g.rotate(angle, x, y);
            g.setFont(fonts[RANDOM.nextInt(fonts.length)]);
            g.setColor(randomDarkColor());
            g.drawString(String.valueOf(text.charAt(i)), x, y);
            g.setTransform(original);
            x += 26 + RANDOM.nextInt(4);
        }

        for (int i = 0; i < 160; i++) {
            g.setColor(randomSoftColor());
            g.fillOval(RANDOM.nextInt(image.getWidth()), RANDOM.nextInt(image.getHeight()), 2, 2);
        }
        g.dispose();

        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        response.setContentType("image/png");
        ImageIO.write(image, "png", response.getOutputStream());
    }

    private Color randomDarkColor() {
        return new Color(20 + RANDOM.nextInt(70), 30 + RANDOM.nextInt(70), 80 + RANDOM.nextInt(100));
    }

    private Color randomSoftColor() {
        return new Color(120 + RANDOM.nextInt(110), 130 + RANDOM.nextInt(100), 150 + RANDOM.nextInt(90));
    }
}
