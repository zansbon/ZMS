package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.projectmanagement.entity.MaterialCost;
import com.example.projectmanagement.mapper.MaterialCostMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/material-cost")
public class MaterialCostController {

    @Autowired
    private MaterialCostMapper materialCostMapper;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<MaterialCost> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.like("name", keyword);
            }
            wrapper.orderByDesc("create_time");
            List<MaterialCost> list = materialCostMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody MaterialCost materialCost) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (materialCost.getId() != null) {
                materialCost.setUpdateTime(LocalDateTime.now());
                materialCostMapper.updateById(materialCost);
            } else {
                materialCost.setCreateTime(LocalDateTime.now());
                materialCost.setDeleted(0);
                materialCostMapper.insert(materialCost);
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
            UpdateWrapper<MaterialCost> wrapper = new UpdateWrapper<>();
            wrapper.eq("id", id).set("deleted", 1);
            materialCostMapper.update(null, wrapper);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}
