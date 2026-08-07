package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.Notebook;
import com.example.projectmanagement.mapper.NotebookMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/notebook")
public class NotebookController {

    @Autowired
    private NotebookMapper notebookMapper;

    // 获取记事本列表（管理员看全部，普通用户看自己的）
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) Long userId,
                                    @RequestParam(required = false) Integer isAdmin) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Notebook> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            // 如果不是管理员，只查自己的
            if (userId != null && (isAdmin == null || isAdmin != 1)) {
                wrapper.eq("user_id", userId);
            }
            wrapper.orderByDesc("create_time");
            List<Notebook> list = notebookMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
        }
        return response;
    }

    // 保存记事本
    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = params.get("id") != null ? Long.valueOf(params.get("id").toString()) : null;
            String title = (String) params.get("title");
            String content = (String) params.get("content");
            Long userId = params.get("userId") != null ? Long.valueOf(params.get("userId").toString()) : null;
            String userName = (String) params.get("userName");
            String attachments = (String) params.get("attachments");

            if (id != null) {
                Notebook notebook = notebookMapper.selectById(id);
                if (notebook != null) {
                    if (title != null) notebook.setTitle(title);
                    if (content != null) notebook.setContent(content);
                    if (attachments != null) notebook.setAttachments(attachments);
                    notebook.setUpdateTime(LocalDateTime.now());
                    notebookMapper.updateById(notebook);
                    response.put("code", 200);
                    response.put("message", "更新成功");
                } else {
                    response.put("code", 404);
                    response.put("message", "记事本不存在");
                }
            } else {
                Notebook notebook = new Notebook();
                notebook.setTitle(title);
                notebook.setContent(content);
                notebook.setUserId(userId);
                notebook.setUserName(userName);
                notebook.setAttachments(attachments);
                notebook.setCreateDate(LocalDateTime.now());
                notebook.setCreateTime(LocalDateTime.now());
                notebook.setUpdateTime(LocalDateTime.now());
                notebook.setDeleted(0);
                notebookMapper.insert(notebook);
                response.put("code", 200);
                response.put("message", "保存成功");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "保存失败: " + e.getMessage());
        }
        return response;
    }

    // 删除记事本
    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Notebook notebook = notebookMapper.selectById(id);
            if (notebook != null) {
                notebook.setDeleted(1);
                notebook.setUpdateTime(LocalDateTime.now());
                notebookMapper.updateById(notebook);
                response.put("code", 200);
                response.put("message", "删除成功");
            } else {
                response.put("code", 404);
                response.put("message", "记事本不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}
