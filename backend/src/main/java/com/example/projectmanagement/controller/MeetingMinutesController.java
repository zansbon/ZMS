package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.projectmanagement.entity.MeetingMinutes;
import com.example.projectmanagement.mapper.MeetingMinutesMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/meeting-minutes")
public class MeetingMinutesController {

    @Autowired
    private MeetingMinutesMapper meetingMinutesMapper;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<MeetingMinutes> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.like("title", keyword);
            }
            wrapper.orderByDesc("create_time");
            List<MeetingMinutes> list = meetingMinutesMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody MeetingMinutes meetingMinutes) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (meetingMinutes.getId() != null) {
                meetingMinutes.setUpdateTime(LocalDateTime.now());
                meetingMinutesMapper.updateById(meetingMinutes);
            } else {
                meetingMinutes.setCreateTime(LocalDateTime.now());
                meetingMinutes.setDeleted(0);
                meetingMinutesMapper.insert(meetingMinutes);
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
            UpdateWrapper<MeetingMinutes> wrapper = new UpdateWrapper<>();
            wrapper.eq("id", id).set("deleted", 1);
            meetingMinutesMapper.update(null, wrapper);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}
