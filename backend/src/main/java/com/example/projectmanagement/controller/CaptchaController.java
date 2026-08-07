package com.example.projectmanagement.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/captcha")
public class CaptchaController {

    private static final Map<String, CaptchaEntry> captchaStore = new ConcurrentHashMap<>();
    private static final int WIDTH = 120;
    private static final int HEIGHT = 40;
    private static final int CODE_LENGTH = 4;
    private static final long EXPIRE_MS = 5 * 60 * 1000;
    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789";

    @GetMapping
    public Map<String, Object> getCaptcha() {
        Map<String, Object> response = new HashMap<>();
        try {
            cleanExpired();

            Random random = new Random();
            StringBuilder code = new StringBuilder();
            for (int i = 0; i < CODE_LENGTH; i++) {
                code.append(CHARS.charAt(random.nextInt(CHARS.length())));
            }

            BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g.setColor(new Color(245, 245, 245));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            for (int i = 0; i < 6; i++) {
                g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
                g.drawLine(random.nextInt(WIDTH), random.nextInt(HEIGHT),
                        random.nextInt(WIDTH), random.nextInt(HEIGHT));
            }

            for (int i = 0; i < 30; i++) {
                g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200)));
                g.fillOval(random.nextInt(WIDTH), random.nextInt(HEIGHT), 2, 2);
            }

            String[] fontNames = {"Arial", "Verdana", "Tahoma", "Georgia"};
            for (int i = 0; i < CODE_LENGTH; i++) {
                g.setFont(new Font(fontNames[random.nextInt(fontNames.length)], Font.BOLD, 24 + random.nextInt(6)));
                g.setColor(new Color(20 + random.nextInt(110), 20 + random.nextInt(110), 20 + random.nextInt(110)));
                double theta = (random.nextDouble() - 0.5) * 0.4;
                int x = 10 + i * 26;
                int y = 28 + random.nextInt(6);
                g.rotate(theta, x, y);
                g.drawString(String.valueOf(code.charAt(i)), x, y);
                g.rotate(-theta, x, y);
            }
            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "png", baos);
            String base64 = Base64.getEncoder().encodeToString(baos.toByteArray());

            String key = java.util.UUID.randomUUID().toString().replace("-", "");
            captchaStore.put(key, new CaptchaEntry(code.toString(), System.currentTimeMillis()));

            response.put("code", 200);
            Map<String, String> data = new HashMap<>();
            data.put("key", key);
            data.put("image", "data:image/png;base64," + base64);
            response.put("data", data);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "生成验证码失败: " + e.getMessage());
        }
        return response;
    }

    public static boolean verify(String key, String inputCode) {
        if (key == null || inputCode == null) return false;
        CaptchaEntry entry = captchaStore.remove(key);
        if (entry == null) return false;
        if (System.currentTimeMillis() - entry.timestamp > EXPIRE_MS) return false;
        return entry.code.equalsIgnoreCase(inputCode);
    }

    private void cleanExpired() {
        long now = System.currentTimeMillis();
        captchaStore.entrySet().removeIf(e -> now - e.getValue().timestamp > EXPIRE_MS);
    }

    private static class CaptchaEntry {
        String code;
        long timestamp;
        CaptchaEntry(String code, long timestamp) {
            this.code = code;
            this.timestamp = timestamp;
        }
    }
}
