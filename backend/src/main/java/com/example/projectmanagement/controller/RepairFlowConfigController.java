package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.RepairFlowConfig;
import com.example.projectmanagement.mapper.RepairFlowConfigMapper;
import com.example.projectmanagement.mapper.UserMapper;
import com.example.projectmanagement.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/repair-flow-config")
public class RepairFlowConfigController {

    @Autowired
    private RepairFlowConfigMapper configMapper;

    @Autowired
    private UserMapper userMapper;

    // 获取流程配置
    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<RepairFlowConfig> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            wrapper.orderByAsc("stage_order");
            List<RepairFlowConfig> list = configMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取流程配置失败: " + e.getMessage());
        }
        return response;
    }

    // 保存流程配置（全量覆盖）
    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Map<String, Object> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            // 先将所有现有配置标记删除
            QueryWrapper<RepairFlowConfig> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            List<RepairFlowConfig> existing = configMapper.selectList(wrapper);
            for (RepairFlowConfig c : existing) {
                c.setDeleted(1);
                c.setUpdateTime(LocalDateTime.now());
                configMapper.updateById(c);
            }

            // 解析前端传来的配置列表
            List<Map<String, Object>> stages = (List<Map<String, Object>>) params.get("stages");
            if (stages != null) {
                for (Map<String, Object> stage : stages) {
                    RepairFlowConfig config = new RepairFlowConfig();
                    config.setStageOrder(Integer.valueOf(stage.get("stageOrder").toString()));
                    config.setStageName(stage.get("stageName") != null ? stage.get("stageName").toString() : "");

                    // userNames 从前端传来
                    config.setUserNames(stage.get("userNames") != null ? stage.get("userNames").toString() : "");
                    config.setUserIds(stage.get("userIds") != null ? stage.get("userIds").toString() : "");

                    config.setCreateTime(LocalDateTime.now());
                    config.setUpdateTime(LocalDateTime.now());
                    config.setDeleted(0);

                    // maxTransferCount（最大转派次数）
                    Object maxTransferObj = stage.get("maxTransferCount");
                    if (maxTransferObj != null) {
                        config.setMaxTransferCount(Integer.valueOf(maxTransferObj.toString()));
                    } else {
                        config.setMaxTransferCount(0);
                    }

                    configMapper.insert(config);
                }
            }

            response.put("code", 200);
            response.put("message", "保存成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "保存失败: " + e.getMessage());
        }
        return response;
    }
}
