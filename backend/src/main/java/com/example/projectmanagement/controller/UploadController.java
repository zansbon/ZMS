package com.example.projectmanagement.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    @Value("${file.upload-dir:#{T(System).getProperty('user.dir') + '/uploads'}}")
    private String uploadDir;

    @PostMapping
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (file.isEmpty()) {
                response.put("code", 400);
                response.put("message", "文件不能为空");
                return response;
            }

            String originalName = file.getOriginalFilename();
            String ext = "";
            if (originalName != null && originalName.contains(".")) {
                ext = originalName.substring(originalName.lastIndexOf("."));
            }

            // 只允许图片、PDF、Word、PPT
            String lower = ext.toLowerCase();
            if (!".jpg".equals(lower) && !".jpeg".equals(lower) && !".png".equals(lower)
                    && !".gif".equals(lower) && !".bmp".equals(lower) && !".pdf".equals(lower)
                    && !".doc".equals(lower) && !".docx".equals(lower)
                    && !".xls".equals(lower) && !".xlsx".equals(lower)
                    && !".ppt".equals(lower) && !".pptx".equals(lower)) {
                response.put("code", 400);
                response.put("message", "仅支持图片、PDF、Word、Excel、PPT文件");
                return response;
            }

            String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();

            File dest = new File(dir, fileName);
            file.transferTo(dest);

            String url = "/api/upload/file/" + fileName;
            response.put("code", 200);
            response.put("message", "上传成功");
            Map<String, String> data = new HashMap<>();
            data.put("url", url);
            data.put("name", originalName);
            response.put("data", data);
        } catch (IOException e) {
            response.put("code", 500);
            response.put("message", "上传失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/file/{fileName}")
    public void getFile(@PathVariable String fileName,
                        @RequestParam(required = false, name = "name") String originalName,
                        javax.servlet.http.HttpServletResponse resp) throws IOException {
        File file = new File(uploadDir, fileName);
        if (!file.exists()) {
            resp.sendError(404);
            return;
        }
        String downloadName = (originalName != null && !originalName.isEmpty()) ? originalName : fileName;
        String lower = fileName.toLowerCase();
        if (lower.endsWith(".pdf")) {
            resp.setContentType("application/pdf");
        } else if (lower.endsWith(".doc") || lower.endsWith(".docx")) {
            resp.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        } else if (lower.endsWith(".xls") || lower.endsWith(".xlsx")) {
            resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        } else if (lower.endsWith(".ppt") || lower.endsWith(".pptx")) {
            resp.setContentType("application/vnd.openxmlformats-officedocument.presentationml.presentation");
        } else if (lower.endsWith(".png")) {
            resp.setContentType("image/png");
        } else if (lower.endsWith(".gif")) {
            resp.setContentType("image/gif");
        } else {
            resp.setContentType("image/jpeg");
        }
        resp.setHeader("Content-Disposition", "attachment; filename=\"" + downloadName + "\"");
        java.nio.file.Files.copy(file.toPath(), resp.getOutputStream());
    }
}
