package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.projectmanagement.entity.Payment;
import com.example.projectmanagement.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            Page<Payment> page = paymentService.listPage(current, size, keyword);
            response.put("code", 200);
            response.put("data", page);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/byProject/{projectId}")
    public Map<String, Object> byProject(@PathVariable Long projectId) {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Payment> list = paymentService.listByProject(projectId);
            BigDecimal total = paymentService.sumByProject(projectId);
            response.put("code", 200);
            response.put("data", list);
            response.put("total", total);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/detail/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Payment payment = paymentService.getById(id);
            if (payment != null && payment.getDeleted() == 0) {
                response.put("code", 200);
                response.put("data", payment);
            } else {
                response.put("code", 404);
                response.put("message", "支出记录不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取详情失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Payment payment) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = paymentService.save(payment);
            if (success) {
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

    @PutMapping("/update")
    public Map<String, Object> update(@RequestBody Payment payment) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = paymentService.update(payment);
            if (success) {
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

    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = paymentService.delete(id);
            if (success) {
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
}
