package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.MaterialApply;
import com.example.projectmanagement.mapper.MaterialApplyMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.sql.DataSource;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/material-apply")
public class MaterialApplyController {

    @Autowired
    private MaterialApplyMapper materialApplyMapper;

    @Autowired
    private DataSource dataSource;

    @Value("${file.upload-dir:#{T(System).getProperty('user.dir') + '/uploads'}}")
    private String uploadDir;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<MaterialApply> wrapper = new QueryWrapper<>();
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.like("project_name", keyword).or().like("applicant", keyword);
            }
            wrapper.orderByDesc("create_time");
            List<MaterialApply> list = materialApplyMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody MaterialApply materialApply) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (materialApply.getId() != null) {
                // 审批操作
                materialApply.setUpdateTime(LocalDateTime.now());
                materialApplyMapper.updateById(materialApply);

                // 审批通过时，自动生成带项目名称水印的图片（只生成勾选的类型）
                if ("已通过".equals(materialApply.getStatus())) {
                    MaterialApply saved = materialApplyMapper.selectById(materialApply.getId());
                    if (saved != null && saved.getProjectName() != null) {
                        String watermarkedFiles = generateWatermarkedFiles(saved.getProjectName(), saved.getDocTypes());
                        if (watermarkedFiles != null) {
                            MaterialApply update = new MaterialApply();
                            update.setId(saved.getId());
                            update.setWatermarkedFiles(watermarkedFiles);
                            materialApplyMapper.updateById(update);
                        }
                    }
                }
            } else {
                materialApply.setStatus("待审批");
                materialApply.setCreateTime(LocalDateTime.now());
                materialApplyMapper.insert(materialApply);
            }
            response.put("code", 200);
            response.put("message", "保存成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "保存失败: " + e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            materialApplyMapper.deleteById(id);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/watermark-settings")
    public Map<String, Object> saveWatermarkSettings(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = dataSource.getConnection()) {
            String[] keys = {"watermarkAngle", "watermarkOpacity", "watermarkFont", "watermarkFontSize"};
            for (String key : keys) {
                Object val = body.get(key);
                if (val != null) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "MERGE INTO sys_setting (setting_key, setting_value) KEY (setting_key) VALUES (?, ?)")) {
                        ps.setString(1, key);
                        ps.setString(2, String.valueOf(val));
                        ps.executeUpdate();
                    }
                }
            }
            response.put("code", 200);
            response.put("message", "保存成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "保存失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/watermark-preview")
    public Map<String, Object> watermarkPreview(@RequestParam(defaultValue = "-30") int angle,
                                                 @RequestParam(defaultValue = "60") int opacity,
                                                 @RequestParam(defaultValue = "SimHei") String font,
                                                 @RequestParam(defaultValue = "项目名称水印预览") String text,
                                                 @RequestParam(defaultValue = "48") int fontSize) {
        Map<String, Object> response = new HashMap<>();
        try {
            int width = 800, height = 600;
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g0 = image.createGraphics();
            g0.setColor(Color.WHITE);
            g0.fillRect(0, 0, width, height);
            g0.dispose();

            BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = result.createGraphics();
            g.drawImage(image, 0, 0, null);

            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g.rotate(Math.toRadians(angle), width / 2.0, height / 2.0);
            int alpha = Math.min(255, Math.max(0, opacity));
            g.setColor(new Color(180, 180, 180, alpha));
            g.setFont(new Font(font, Font.BOLD, fontSize));

            int stepX = 350;
            int stepY = 250;
            for (int y = -height; y < height * 2; y += stepY) {
                for (int x = -width; x < width * 2; x += stepX) {
                    g.drawString(text, x, y);
                }
            }
            g.dispose();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(result, "PNG", baos);
            String base64 = Base64.getEncoder().encodeToString(baos.toByteArray());
            response.put("code", 200);
            response.put("data", "data:image/png;base64," + base64);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "预览失败: " + e.getMessage());
        }
        return response;
    }

    /**
     * 生成带项目名称水印的图片文件（只生成勾选的类型）
     */
    private String generateWatermarkedFiles(String projectName, String docTypes) {
        try {
            // 读取水印设置
            int wmAngle = -30;
            int wmOpacity = 60;
            String wmFont = "SimHei";
            int wmFontSize = 48;
            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT setting_key, setting_value FROM sys_setting WHERE setting_key LIKE 'watermark%'")) {
                while (rs.next()) {
                    String key = rs.getString("setting_key");
                    String val = rs.getString("setting_value");
                    switch (key) {
                        case "watermarkAngle": wmAngle = Integer.parseInt(val); break;
                        case "watermarkOpacity": wmOpacity = Integer.parseInt(val); break;
                        case "watermarkFont": wmFont = val; break;
                        case "watermarkFontSize": wmFontSize = Integer.parseInt(val); break;
                    }
                }
            } catch (Exception ignored) {}

            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            List<String> files = new java.util.ArrayList<>();
            String types = docTypes != null ? docTypes : "";

            if (types.contains("营业执照")) {
                String fileName = "watermark_" + UUID.randomUUID().toString().substring(0, 8) + "_license.png";
                addWatermarkToImage(new File(dir, "营业执照.png"), new File(dir, fileName), projectName, wmAngle, wmOpacity, wmFont, wmFontSize);
                files.add("/api/upload/file/" + fileName);
            }
            if (types.contains("法人身份证")) {
                String fileName = "watermark_" + UUID.randomUUID().toString().substring(0, 8) + "_idcard.png";
                addWatermarkToImage(new File(dir, "法人身份证.png"), new File(dir, fileName), projectName, wmAngle, wmOpacity, wmFont, wmFontSize);
                files.add("/api/upload/file/" + fileName);
            }

            return files.isEmpty() ? null : String.join(",", files);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 在原始图片上添加项目名称水印（斜角排列，半透明）
     */
    private void addWatermarkToImage(File sourceFile, File outputFile, String projectName,
                                       int angle, int opacity, String fontName, int fontSize) throws IOException {
        BufferedImage sourceImage = ImageIO.read(sourceFile);
        if (sourceImage == null) {
            sourceImage = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
            Graphics2D g0 = sourceImage.createGraphics();
            g0.setColor(Color.WHITE);
            g0.fillRect(0, 0, 800, 600);
            g0.dispose();
        }

        int width = sourceImage.getWidth();
        int height = sourceImage.getHeight();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.drawImage(sourceImage, 0, 0, null);

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.rotate(Math.toRadians(angle), width / 2.0, height / 2.0);
        int alpha = Math.min(255, Math.max(0, opacity));
        g.setColor(new Color(180, 180, 180, alpha));
        g.setFont(new Font(fontName, Font.BOLD, fontSize));

        int stepX = 350;
        int stepY = 250;
        for (int y = -height; y < height * 2; y += stepY) {
            for (int x = -width; x < width * 2; x += stepX) {
                g.drawString(projectName, x, y);
            }
        }

        g.dispose();
        ImageIO.write(image, "PNG", outputFile);
    }
}
