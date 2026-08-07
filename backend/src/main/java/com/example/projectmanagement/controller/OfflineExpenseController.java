package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.projectmanagement.entity.OfflineExpense;
import com.example.projectmanagement.mapper.OfflineExpenseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/offline-expense")
public class OfflineExpenseController {

    @Autowired
    private OfflineExpenseMapper offlineExpenseMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<OfflineExpense> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.like("project_name", keyword);
            }
            wrapper.orderByDesc("create_time");
            List<OfflineExpense> list = offlineExpenseMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody OfflineExpense offlineExpense) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (offlineExpense.getId() != null) {
                offlineExpense.setUpdateTime(LocalDateTime.now());
                offlineExpenseMapper.updateById(offlineExpense);
            } else {
                offlineExpense.setCreateTime(LocalDateTime.now());
                offlineExpense.setDeleted(0);
                offlineExpenseMapper.insert(offlineExpense);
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
            UpdateWrapper<OfflineExpense> wrapper = new UpdateWrapper<>();
            wrapper.eq("id", id).set("deleted", 1);
            offlineExpenseMapper.update(null, wrapper);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/debug-schema")
    public Map<String, Object> debugSchema() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<String> columns = jdbcTemplate.queryForList(
                "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = 'OFFLINE_EXPENSE'", String.class);
            response.put("code", 200);
            response.put("columns", columns);
            List<Map<String, Object>> sample = jdbcTemplate.queryForList("SELECT * FROM offline_expense WHERE deleted=0 LIMIT 1");
            response.put("sample", sample);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }
        return response;
    }

    @PostMapping("/fix-amount")
    public Map<String, Object> fixAmount() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 将支出类（运营支出/项目支出）的正数金额改为负数
            int rows = jdbcTemplate.update(
                "UPDATE offline_expense SET amount = -amount WHERE deleted=0 AND main_category IN ('运营支出','项目支出') AND amount > 0");
            response.put("code", 200);
            response.put("message", "修复成功，共更新 " + rows + " 条记录");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "修复失败: " + e.getMessage());
        }
        return response;
    }
}
