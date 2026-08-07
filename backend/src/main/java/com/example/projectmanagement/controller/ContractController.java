package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.projectmanagement.entity.Contract;
import com.example.projectmanagement.service.ContractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contract")
public class ContractController {

    @Autowired
    private ContractService contractService;

    @GetMapping("/list")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") int current,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String contractType) {
        Map<String, Object> response = new HashMap<>();
        try {
            Page<Contract> page = contractService.listPage(current, size, keyword, contractType);
            response.put("code", 200);
            response.put("data", page);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/all")
    public Map<String, Object> all() {
        Map<String, Object> response = new HashMap<>();
        try {
            List<Contract> list = contractService.listAll();
            response.put("code", 200);
            response.put("data", list);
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
            Contract contract = contractService.getById(id);
            if (contract != null && contract.getDeleted() == 0) {
                response.put("code", 200);
                response.put("data", contract);
            } else {
                response.put("code", 404);
                response.put("message", "合同不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取详情失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Contract contract) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = contractService.save(contract);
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
    public Map<String, Object> update(@RequestBody Contract contract) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean success = contractService.update(contract);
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
            boolean success = contractService.delete(id);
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
