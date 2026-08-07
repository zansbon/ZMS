package com.example.projectmanagement.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/status")
public class StatusController {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/schema")
    public Map<String, Object> getDatabaseSchema() {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> tables = new ArrayList<>();
        
        try (Connection conn = dataSource.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            
            // 获取所有表
            ResultSet tablesRs = metaData.getTables(null, null, "%", new String[]{"TABLE"});
            while (tablesRs.next()) {
                String tableName = tablesRs.getString("TABLE_NAME");
                // 过滤系统表
                if (tableName.startsWith("SYS_") || tableName.startsWith("_")) {
                    continue;
                }
                
                Map<String, Object> tableInfo = new HashMap<>();
                tableInfo.put("name", tableName);
                
                // 获取表字段
                List<Map<String, Object>> columns = new ArrayList<>();
                ResultSet columnsRs = metaData.getColumns(null, null, tableName, "%");
                while (columnsRs.next()) {
                    Map<String, Object> column = new HashMap<>();
                    column.put("name", columnsRs.getString("COLUMN_NAME"));
                    column.put("type", columnsRs.getString("TYPE_NAME"));
                    column.put("size", columnsRs.getInt("COLUMN_SIZE"));
                    column.put("nullable", columnsRs.getInt("NULLABLE") == DatabaseMetaData.columnNullable);
                    column.put("defaultValue", columnsRs.getString("COLUMN_DEF"));
                    column.put("comment", columnsRs.getString("REMARKS"));
                    columns.add(column);
                }
                columnsRs.close();
                
                tableInfo.put("columns", columns);
                tables.add(tableInfo);
            }
            tablesRs.close();
            
            response.put("code", 200);
            response.put("data", tables);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取表结构失败: " + e.getMessage());
        }
        
        return response;
    }

    @GetMapping("/table-counts")
    public Map<String, Object> getTableCounts() {
        Map<String, Object> response = new HashMap<>();
        try {
            String[] tables = {"customer","customer_person","supplier","offline_expense","product_catalog","quote_item","quote_project","material_apply","material_cost","meeting_minutes","absence_record","sys_log"};
            Map<String, Integer> counts = new java.util.LinkedHashMap<>();
            for (String table : tables) {
                try {
                    Integer cnt = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Integer.class);
                    counts.put(table, cnt != null ? cnt : 0);
                } catch (Exception e) {
                    counts.put(table, -1);
                }
            }
            response.put("code", 200);
            response.put("data", counts);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }
        return response;
    }
}
