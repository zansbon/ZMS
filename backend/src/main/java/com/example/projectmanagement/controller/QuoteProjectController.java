package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.projectmanagement.entity.QuoteProject;
import com.example.projectmanagement.entity.QuoteItem;
import com.example.projectmanagement.mapper.QuoteProjectMapper;
import com.example.projectmanagement.mapper.QuoteItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quote-project")
public class QuoteProjectController {

    @Autowired
    private QuoteProjectMapper quoteProjectMapper;

    @Autowired
    private QuoteItemMapper quoteItemMapper;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<QuoteProject> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.like("project_name", keyword);
            }
            wrapper.orderByDesc("create_time");
            List<QuoteProject> list = quoteProjectMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/items")
    public Map<String, Object> items(@RequestParam Long projectId) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<QuoteItem> wrapper = new QueryWrapper<>();
            wrapper.eq("project_id", projectId);
            wrapper.eq("deleted", 0);
            wrapper.orderByAsc("item_no");
            List<QuoteItem> list = quoteItemMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取报价项列表失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody QuoteProject quoteProject) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (quoteProject.getId() != null) {
                quoteProject.setUpdateTime(LocalDateTime.now());
                quoteProjectMapper.updateById(quoteProject);
            } else {
                quoteProject.setCreateTime(LocalDateTime.now());
                quoteProject.setDeleted(0);
                quoteProjectMapper.insert(quoteProject);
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
            UpdateWrapper<QuoteProject> wrapper = new UpdateWrapper<>();
            wrapper.eq("id", id).set("deleted", 1);
            quoteProjectMapper.update(null, wrapper);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}
