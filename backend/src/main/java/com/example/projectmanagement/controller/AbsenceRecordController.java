package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.AbsenceRecord;
import com.example.projectmanagement.mapper.AbsenceRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/absence-record")
public class AbsenceRecordController {

    @Autowired
    private AbsenceRecordMapper absenceRecordMapper;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<AbsenceRecord> wrapper = new QueryWrapper<>();
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.like("user_name", keyword);
            }
            wrapper.orderByDesc("create_time");
            List<AbsenceRecord> list = absenceRecordMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody AbsenceRecord absenceRecord) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (absenceRecord.getId() != null) {
                absenceRecordMapper.updateById(absenceRecord);
            } else {
                absenceRecord.setCreateTime(LocalDateTime.now());
                absenceRecordMapper.insert(absenceRecord);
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
            absenceRecordMapper.deleteById(id);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}
