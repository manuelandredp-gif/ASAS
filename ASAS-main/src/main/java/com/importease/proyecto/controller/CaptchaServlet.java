package com.importease.proyecto.controller;

import javax.imageio.ImageIO;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.security.SecureRandom;

@WebServlet("/captcha")
public class CaptchaServlet extends HttpServlet {
    private static final String CAPTCHA_KEY = "captcha_answer";
    private static final String CAPTCHA_EXPIRES_KEY = "captcha_expires_at";
    private static final long CAPTCHA_TTL_MS = 180_000L;
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    static {
        System.setProperty("java.awt.headless", "true");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        SecureRandom random = new SecureRandom();

        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            text.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        String captchaText = text.toString();

        HttpSession session = request.getSession();
        session.setAttribute(CAPTCHA_KEY, captchaText);
        session.setAttribute(CAPTCHA_EXPIRES_KEY, System.currentTimeMillis() + CAPTCHA_TTL_MS);

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        try {
            renderAwtCaptcha(response, captchaText, random);
        } catch (Exception | Error ex) {
            com.importease.proyecto.service.LoggerUtil.warn("CaptchaServlet: fallback activado: " + ex.getMessage());
            renderFallbackImage(response, captchaText);
        }
    }

    private void renderAwtCaptcha(HttpServletResponse response, String captchaText, SecureRandom random) throws IOException {
        final int width = 280;
        final int height = 76;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            GradientPaint gradient = new GradientPaint(0, 0, new Color(246, 250, 255), width, height, new Color(232, 240, 255));
            g.setPaint(gradient);
            g.fillRect(0, 0, width, height);

            g.setColor(new Color(209, 220, 241));
            g.setStroke(new BasicStroke(1.2f));
            g.drawRoundRect(1, 1, width - 3, height - 3, 18, 18);

            for (int i = 0; i < 120; i++) {
                int alpha = 24 + random.nextInt(44);
                g.setColor(new Color(63, 117, 245, alpha));
                int size = 1 + random.nextInt(3);
                g.fillOval(random.nextInt(width), random.nextInt(height), size, size);
            }

            for (int i = 0; i < 3; i++) {
                g.setColor(new Color(67, 118, 247, 40 + random.nextInt(40)));
                g.setStroke(new BasicStroke(1.3f + random.nextFloat() * 0.8f));
                int x1 = random.nextInt(width / 5);
                int y1 = 10 + random.nextInt(height - 20);
                int ctrlx1 = width / 3 + random.nextInt(width / 4);
                int ctrly1 = random.nextInt(height);
                int x2 = width - random.nextInt(width / 5);
                int y2 = 10 + random.nextInt(height - 20);
                java.awt.geom.QuadCurve2D curve = new java.awt.geom.QuadCurve2D.Float(x1, y1, ctrlx1, ctrly1, x2, y2);
                g.draw(curve);
            }

            String[] fontNames = {"SansSerif", "Dialog", "Serif"};
            g.setColor(new Color(9, 27, 75));
            for (int i = 0; i < captchaText.length(); i++) {
                char c = captchaText.charAt(i);
                Font font = new Font(fontNames[random.nextInt(fontNames.length)], Font.BOLD, 36 + random.nextInt(4));
                g.setFont(font);

                java.awt.geom.AffineTransform original = g.getTransform();
                double angle = (random.nextDouble() - 0.5) * 0.45;
                int baseX = 42 + (i * 43);
                int x = baseX + random.nextInt(8);
                int y = 48 + random.nextInt(8);

                g.rotate(angle, x, y);
                g.drawString(String.valueOf(c), x, y);
                g.setTransform(original);
            }

            for (int i = 0; i < 4; i++) {
                g.setColor(new Color(34, 97, 230, 42 + random.nextInt(24)));
                int size = 4 + random.nextInt(6);
                g.fillOval(28 + random.nextInt(width - 56), 14 + random.nextInt(height - 28), size, size);
            }
        } finally {
            g.dispose();
        }

        response.setContentType("image/png");
        ImageIO.write(image, "png", response.getOutputStream());
    }

    private void renderFallbackImage(HttpServletResponse response, String captchaText) throws IOException {
        final int width = 280;
        final int height = 76;
        int[] pixels = new int[width * height];

        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = 0xFFF3F8FF;
        }
        for (int x = 12; x < width - 12; x++) {
            pixels[8 * width + x] = 0xFFD8E3F6;
            pixels[(height - 9) * width + x] = 0xFFD8E3F6;
        }

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        img.setRGB(0, 0, width, height, pixels, 0, width);

        response.setContentType("image/png");
        ImageIO.write(img, "png", response.getOutputStream());
    }
}
