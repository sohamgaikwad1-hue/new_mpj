package com.campus.service;

import java.security.SecureRandom;

public class VerificationCodeService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String CAPTCHA_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    public String generateCode() {
        return String.valueOf(100000 + RANDOM.nextInt(900000));
    }

    public CaptchaChallenge generateCaptcha() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            text.append(CAPTCHA_CHARS.charAt(RANDOM.nextInt(CAPTCHA_CHARS.length())));
        }
        return new CaptchaChallenge("Enter the text shown in the image", text.toString());
    }

    public boolean matches(String expected, String actual) {
        return expected != null && actual != null && expected.trim().equalsIgnoreCase(actual.trim());
    }

    public static class CaptchaChallenge {
        private final String question;
        private final String answer;

        public CaptchaChallenge(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }

        public String getQuestion() {
            return question;
        }

        public String getAnswer() {
            return answer;
        }
    }
}
