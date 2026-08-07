package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.projectmanagement.entity.Expense;
import com.example.projectmanagement.mapper.ExpenseMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/expense")
public class ExpenseController {

    @Autowired
    private ExpenseMapper expenseMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String expenseStatus) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Expense> wrapper = new QueryWrapper<>();
            if (userId != null) wrapper.eq("user_id", userId);
            if (expenseStatus != null && !expenseStatus.isEmpty()) {
                wrapper.eq("expense_status", expenseStatus);
            }
            wrapper.orderByDesc("create_time");
            List<Expense> list = expenseMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/pending")
    public Map<String, Object> pending() {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Expense> wrapper = new QueryWrapper<>();
            wrapper.eq("expense_status", "PENDING");
            wrapper.orderByAsc("create_time");
            List<Expense> list = expenseMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取待审批列表失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Expense expense) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 金额自动存负数
            if (expense.getAmount() != null && expense.getAmount().compareTo(java.math.BigDecimal.ZERO) > 0) {
                expense.setAmount(expense.getAmount().negate());
            }
            expense.setExpenseStatus("PENDING");
            expense.setCreateTime(LocalDateTime.now());
            int result = expenseMapper.insert(expense);
            if (result > 0) {
                response.put("code", 200);
                response.put("message", "保存成功");
            } else {
                response.put("code", 500);
                response.put("message", "保存失败");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "保存失败: " + e.getMessage());
        }
        return response;
    }

    @PutMapping("/update/{id}")
    public Map<String, Object> update(@PathVariable Long id, @RequestBody Expense expense) {
        Map<String, Object> response = new HashMap<>();
        try {
            expense.setId(id);
            int result = expenseMapper.updateById(expense);
            if (result > 0) {
                response.put("code", 200);
                response.put("message", "更新成功");
            } else {
                response.put("code", 500);
                response.put("message", "更新失败");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/approve/{id}")
    public Map<String, Object> approve(@PathVariable Long id, @RequestParam String action) {
        Map<String, Object> response = new HashMap<>();
        try {
            Expense expense = expenseMapper.selectById(id);
            if (expense != null) {
                expense.setExpenseStatus("APPROVED".equals(action) ? "APPROVED" : "REJECTED");
                int result = expenseMapper.updateById(expense);
                if (result > 0) {
                    response.put("code", 200);
                    response.put("message", "审批成功");
                } else {
                    response.put("code", 500);
                    response.put("message", "审批失败");
                }
            } else {
                response.put("code", 404);
                response.put("message", "记录不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "审批失败: " + e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            int result = expenseMapper.deleteById(id);
            if (result > 0) {
                response.put("code", 200);
                response.put("message", "删除成功");
            } else {
                response.put("code", 500);
                response.put("message", "删除失败");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/fix-amount")
    public Map<String, Object> fixAmount() {
        Map<String, Object> response = new HashMap<>();
        try {
            int rows = jdbcTemplate.update(
                "UPDATE expense SET amount = -amount WHERE amount > 0");
            response.put("code", 200);
            response.put("message", "修复成功，共更新 " + rows + " 条记录");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "修复失败: " + e.getMessage());
        }
        return response;
    }
}
