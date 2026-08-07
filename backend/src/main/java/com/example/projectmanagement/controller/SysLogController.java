package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.SysLog;
import com.example.projectmanagement.mapper.SysLogMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sys-log")
public class SysLogController {

    @Autowired
    private SysLogMapper sysLogMapper;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<SysLog> wrapper = new QueryWrapper<>();
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.like("username", keyword);
            }
            wrapper.orderByDesc("create_time");
            List<SysLog> list = sysLogMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody SysLog sysLog) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (sysLog.getId() != null) {
                sysLogMapper.updateById(sysLog);
            } else {
                sysLog.setCreateTime(LocalDateTime.now());
                sysLogMapper.insert(sysLog);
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
            sysLogMapper.deleteById(id);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}
