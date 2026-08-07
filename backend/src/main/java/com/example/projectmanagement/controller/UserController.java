package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.User;
import com.example.projectmanagement.entity.UserPermission;
import com.example.projectmanagement.mapper.UserMapper;
import com.example.projectmanagement.mapper.UserPermissionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserPermissionMapper permissionMapper;

    private static final List<String> ALL_MODULES = Arrays.asList(
            "home", "project", "contract", "finance", "outing", "expense", "product-list", "rules", "invoice", "settings", "workbench", "warranty",
            "customer", "supplier", "quote", "material-apply", "material-cost", "meeting-minutes", "absence-record", "product-catalog"
    );

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<User> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            wrapper.orderByAsc("id");
            List<User> users = userMapper.selectList(wrapper);
            // 不返回密码到前端
            for (User u : users) { u.setPassword(null); }
            response.put("code", 200);
            response.put("data", users);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取用户列表失败: " + e.getMessage());
        }
        return response;
    }

    // 获取用户密码（仅管理员）
    @GetMapping("/password/{id}")
    public Map<String, Object> getPassword(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userMapper.selectById(id);
            if (user == null || user.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "用户不存在");
            } else {
                response.put("code", 200);
                response.put("data", user.getPassword() != null ? user.getPassword() : "");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取密码失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (user.getId() == null) {
                // 新增 - 检查用户名是否已存在
                QueryWrapper<User> check = new QueryWrapper<>();
                check.eq("username", user.getUsername());
                check.eq("deleted", 0);
                check.last("LIMIT 1");
                if (userMapper.selectOne(check) != null) {
                    response.put("code", 400);
                    response.put("message", "用户名已存在");
                    return response;
                }
                user.setCreateTime(LocalDateTime.now());
                user.setUpdateTime(LocalDateTime.now());
                if (user.getStatus() == null) user.setStatus(1);
                if (user.getDeleted() == null) user.setDeleted(0);
                userMapper.insert(user);

                // 为新用户创建默认权限（全部模块可查看）
                for (String module : ALL_MODULES) {
                    UserPermission perm = new UserPermission();
                    perm.setUserId(user.getId());
                    perm.setModule(module);
                    perm.setCanView(true);
                    perm.setCanAdd(true);
                    perm.setCanEdit(true);
                    perm.setCanDelete(true);
                    permissionMapper.insert(perm);
                }
            } else {
                user.setUpdateTime(LocalDateTime.now());
                userMapper.updateById(user);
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
            if (id == 1) {
                response.put("code", 400);
                response.put("message", "不能删除超级管理员");
                return response;
            }
            User user = userMapper.selectById(id);
            if (user != null) {
                user.setDeleted(1);
                user.setUpdateTime(LocalDateTime.now());
                userMapper.updateById(user);
            }
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }

    // ========== 权限管理 ==========

    @GetMapping("/permission/{userId}")
    public Map<String, Object> getPermissions(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<UserPermission> wrapper = new QueryWrapper<>();
            wrapper.eq("user_id", userId);
            List<UserPermission> perms = permissionMapper.selectList(wrapper);

            // 如果没有权限记录，只返回空列表（不自动创建权限，需要管理员手动分配）
            if (perms.isEmpty()) {
                // 新用户默认没有任何权限，需要管理员在系统设置中分配
                response.put("code", 200);
                response.put("data", new ArrayList<UserPermission>());
                return response;
            } else {
                // 补充缺失的模块权限
                Set<String> existModules = new HashSet<>();
                for (UserPermission p : perms) {
                    existModules.add(p.getModule());
                }
                for (String module : ALL_MODULES) {
                    if (!existModules.contains(module)) {
                        // 只补充缺失的模块记录，权限全部为false（需要管理员手动设置）
                        UserPermission perm = new UserPermission();
                        perm.setUserId(userId);
                        perm.setModule(module);
                        perm.setCanView(false);
                        perm.setCanAdd(false);
                        perm.setCanEdit(false);
                        perm.setCanDelete(false);
                        permissionMapper.insert(perm);
                        perms.add(perm);
                    }
                }
            }

            response.put("code", 200);
            response.put("data", perms);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取权限失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/permission/save")
    public Map<String, Object> savePermissions(@RequestBody List<UserPermission> permissions) {
        Map<String, Object> response = new HashMap<>();
        try {
            for (UserPermission perm : permissions) {
                if (perm.getId() != null) {
                    permissionMapper.updateById(perm);
                } else {
                    permissionMapper.insert(perm);
                }
            }
            response.put("code", 200);
            response.put("message", "权限保存成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "权限保存失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/changePassword")
    public Map<String, Object> changePassword(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = Long.valueOf(body.get("id").toString());
            String oldPassword = (String) body.get("oldPassword");
            String newPassword = (String) body.get("newPassword");

            User user = userMapper.selectById(id);
            if (user == null || user.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "用户不存在");
            } else if (!user.getPassword().equals(oldPassword)) {
                response.put("code", 400);
                response.put("message", "当前密码错误");
            } else {
                user.setPassword(newPassword);
                userMapper.updateById(user);
                response.put("code", 200);
                response.put("message", "密码修改成功");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "密码修改失败: " + e.getMessage());
        }
        return response;
    }
}
