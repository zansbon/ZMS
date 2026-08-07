package com.example.projectmanagement.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/settings")
public class SettingsController {

    @Autowired
    private DataSource dataSource;

    @GetMapping
    public Map<String, Object> getSettings() {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT setting_key, setting_value FROM sys_setting")) {
            Map<String, String> data = new HashMap<>();
            while (rs.next()) {
                data.put(rs.getString("setting_key"), rs.getString("setting_value"));
            }
            // 默认值
            data.putIfAbsent("systemName", "项目管理系统");
            data.putIfAbsent("version", "1.0.0");
            response.put("code", 200);
            response.put("data", data);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取设置失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping
    public Map<String, Object> saveSettings(@RequestBody Map<String, String> settings) {
        Map<String, Object> response = new HashMap<>();
        try (Connection conn = dataSource.getConnection()) {
            for (Map.Entry<String, String> entry : settings.entrySet()) {
                // MERGE 语法（H2 支持）
                try (PreparedStatement ps = conn.prepareStatement(
                        "MERGE INTO sys_setting (setting_key, setting_value) KEY (setting_key) VALUES (?, ?)")) {
                    ps.setString(1, entry.getKey());
                    ps.setString(2, entry.getValue());
                    ps.executeUpdate();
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
}
