package com.example.projectmanagement.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api/soft")
public class SoftController {

    @Value("${file.upload-dir:#{T(System).getProperty('user.dir') + '/uploads'}}")
    private String uploadDir;

    private String getSoftDir() {
        return System.getProperty("user.dir") + "/soft";
    }

    // 列出 soft 目录下的文件
    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> response = new HashMap<>();
        try {
            File dir = new File(getSoftDir());
            if (!dir.exists() || !dir.isDirectory()) {
                response.put("code", 200);
                response.put("data", new ArrayList<>());
                return response;
            }
            File[] files = dir.listFiles(File::isFile);
            List<Map<String, Object>> fileList = new ArrayList<>();
            if (files != null) {
                Arrays.sort(files, Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER));
                for (File f : files) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("name", f.getName());
                    item.put("size", f.length());
                    item.put("sizeText", formatSize(f.length()));
                    fileList.add(item);
                }
            }
            response.put("code", 200);
            response.put("data", fileList);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取文件列表失败: " + e.getMessage());
        }
        return response;
    }

    // 下载文件
    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse resp) throws IOException {
        File file = new File(getSoftDir(), fileName);
        if (!file.exists()) {
            resp.sendError(404);
            return;
        }
        resp.setContentType("application/octet-stream");
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20") + "\"");
        resp.setContentLengthLong(file.length());
        java.nio.file.Files.copy(file.toPath(), resp.getOutputStream());
    }

    private String formatSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.1f KB", size / 1024.0);
        if (size < 1024 * 1024 * 1024) return String.format("%.1f MB", size / (1024.0 * 1024));
        return String.format("%.2f GB", size / (1024.0 * 1024 * 1024));
    }
}
