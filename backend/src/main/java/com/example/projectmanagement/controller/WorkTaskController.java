package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.WorkTask;
import com.example.projectmanagement.mapper.WorkTaskMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/work-task")
public class WorkTaskController {

    @Autowired
    private WorkTaskMapper workTaskMapper;

    // 获取列表 - 管理员获取所有，员工获取分配给自己的
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) Long userId,
                                    @RequestParam(required = false) Integer roleId) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<WorkTask> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            // 如果是员工(roleId != 1 且 id != 1)，只查看分配给自己的事务
            if (roleId != null && userId != null && roleId != 1 && userId != 1) {
                wrapper.eq("assign_to_user_id", userId);
            }
            wrapper.orderByDesc("create_time");
            List<WorkTask> list = workTaskMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    // 获取单条详情
    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            WorkTask task = workTaskMapper.selectById(id);
            if (task != null && task.getDeleted() == 0) {
                response.put("code", 200);
                response.put("data", task);
            } else {
                response.put("code", 404);
                response.put("message", "事务不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
        }
        return response;
    }

    // 新增/编辑事务（管理员操作）
    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            WorkTask task = new WorkTask();
            
            // 处理ID
            if (params.get("id") != null) {
                task.setId(Long.valueOf(params.get("id").toString()));
            }
            
            // 基本字段
            task.setTitle(params.get("title") != null ? params.get("title").toString() : null);
            task.setContent(params.get("content") != null ? params.get("content").toString() : null);
            task.setProgress(params.get("progress") != null ? params.get("progress").toString() : null);
            
            // 处理日期
            if (params.get("deadline") != null && !params.get("deadline").toString().isEmpty()) {
                String deadlineStr = params.get("deadline").toString();
                try {
                    task.setDeadline(LocalDateTime.parse(deadlineStr + "T00:00:00"));
                } catch (Exception e) {
                    // 尝试其他格式
                    task.setDeadline(LocalDateTime.parse(deadlineStr));
                }
            }
            
            // 处理用户ID
            if (params.get("assignToUserId") != null) {
                task.setAssignToUserId(Long.valueOf(params.get("assignToUserId").toString()));
            }
            task.setAssignToUserName(params.get("assignToUserName") != null ? params.get("assignToUserName").toString() : null);
            
            if (params.get("createUserId") != null) {
                task.setCreateUserId(Long.valueOf(params.get("createUserId").toString()));
            }
            task.setCreateUserName(params.get("createUserName") != null ? params.get("createUserName").toString() : null);
            
            // 处理completed
            if (params.get("completed") != null) {
                task.setCompleted(Integer.valueOf(params.get("completed").toString()));
            }
            
            // 处理附件
            task.setAttachments(params.get("attachments") != null ? params.get("attachments").toString() : null);
            
            if (task.getId() == null) {
                // 新增
                task.setCreateTime(LocalDateTime.now());
                task.setUpdateTime(LocalDateTime.now());
                task.setSubmitTime(LocalDateTime.now());
                if (task.getDeleted() == null) task.setDeleted(0);
                if (task.getCompleted() == null) task.setCompleted(0);
                workTaskMapper.insert(task);
            } else {
                // 编辑
                task.setUpdateTime(LocalDateTime.now());
                workTaskMapper.updateById(task);
            }
            response.put("code", 200);
            response.put("message", "保存成功");
        } catch (Exception e) {
            e.printStackTrace();
            response.put("code", 500);
            response.put("message", "保存失败: " + e.getMessage());
        }
        return response;
    }

    // 删除事务（管理员操作）
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            WorkTask task = workTaskMapper.selectById(id);
            if (task != null) {
                task.setDeleted(1);
                task.setUpdateTime(LocalDateTime.now());
                workTaskMapper.updateById(task);
            }
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }

    // 更新进展（员工操作）
    @PostMapping("/update-progress")
    public Map<String, Object> updateProgress(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = Long.valueOf(params.get("id").toString());
            String progress = params.get("progress") != null ? params.get("progress").toString() : "";
            
            WorkTask task = workTaskMapper.selectById(id);
            if (task != null && task.getDeleted() == 0) {
                task.setProgress(progress);
                task.setUpdateTime(LocalDateTime.now());
                workTaskMapper.updateById(task);
                response.put("code", 200);
                response.put("message", "更新成功");
            } else {
                response.put("code", 404);
                response.put("message", "事务不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
        }
        return response;
    }

    // 更新已办状态（管理员操作）
    @PostMapping("/update-completed")
    public Map<String, Object> updateCompleted(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = Long.valueOf(params.get("id").toString());
            Integer completed = Integer.valueOf(params.get("completed").toString());
            
            WorkTask task = workTaskMapper.selectById(id);
            if (task != null && task.getDeleted() == 0) {
                task.setCompleted(completed);
                task.setUpdateTime(LocalDateTime.now());
                workTaskMapper.updateById(task);
                response.put("code", 200);
                response.put("message", "更新成功");
            } else {
                response.put("code", 404);
                response.put("message", "事务不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
        }
        return response;
    }
}
