package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.Outing;
import com.example.projectmanagement.mapper.OutingMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/outing")
public class OutingController {

    @Autowired
    private OutingMapper outingMapper;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Outing> wrapper = new QueryWrapper<>();
            if (userId != null) wrapper.eq("user_id", userId);
            wrapper.orderByDesc("create_time");
            List<Outing> list = outingMapper.selectList(wrapper);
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
            QueryWrapper<Outing> wrapper = new QueryWrapper<>();
            wrapper.eq("status", "待审批");
            wrapper.orderByAsc("create_time");
            List<Outing> list = outingMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取待审批列表失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Outing outing) {
        Map<String, Object> response = new HashMap<>();
        try {
            outing.setStatus("待审批");
            outing.setCreateTime(LocalDateTime.now());
            outingMapper.insert(outing);
            response.put("code", 200);
            response.put("message", "提交成功，等待审批");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "提交失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Outing outing) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (outing.getId() == null) {
                response.put("code", 400);
                response.put("message", "缺少ID");
                return response;
            }
            outingMapper.updateById(outing);
            response.put("code", 200);
            response.put("message", "更新成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/approve/{id}")
    public Map<String, Object> approve(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Outing outing = outingMapper.selectById(id);
            if (outing == null) {
                response.put("code", 404);
                response.put("message", "记录不存在");
                return response;
            }
            String action = (String) params.get("action");
            String remark = (String) params.get("remark");
            Long approverId = params.get("approverId") != null ? Long.valueOf(params.get("approverId").toString()) : null;
            outing.setStatus("approve".equals(action) ? "已批准" : "已驳回");
            outing.setApproverId(approverId);
            outing.setApproveRemark(remark);
            outingMapper.updateById(outing);
            response.put("code", 200);
            response.put("message", "审批完成");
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
            outingMapper.deleteById(id);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}
