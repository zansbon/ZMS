package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.Role;
import com.example.projectmanagement.entity.RolePermission;
import com.example.projectmanagement.entity.UserPermission;
import com.example.projectmanagement.mapper.RoleMapper;
import com.example.projectmanagement.mapper.RolePermissionMapper;
import com.example.projectmanagement.mapper.UserPermissionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleMapper roleMapper;

    @Autowired
    private RolePermissionMapper rolePermissionMapper;

    @Autowired
    private UserPermissionMapper userPermissionMapper;

    private static final List<String> ALL_MODULES = Arrays.asList(
            "home", "project", "contract", "finance", "outing", "expense", "product-list", "rules", "invoice", "settings", "workbench", "warranty",
            "customer", "supplier", "quote", "material-apply", "material-cost", "meeting-minutes", "absence-record", "product-catalog"
    );

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Role> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            wrapper.orderByAsc("id");
            List<Role> roles = roleMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", roles);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取角色列表失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Role role = roleMapper.selectById(id);
            if (role == null || role.getDeleted() == 1) {
                response.put("code", 404);
                response.put("message", "角色不存在");
            } else {
                // 获取该角色的权限，并补全所有模块
                QueryWrapper<RolePermission> permWrapper = new QueryWrapper<>();
                permWrapper.eq("role_id", id);
                List<RolePermission> dbPerms = rolePermissionMapper.selectList(permWrapper);
                Map<String, RolePermission> permMap = new HashMap<>();
                for (RolePermission rp : dbPerms) {
                    permMap.put(rp.getModule(), rp);
                }
                List<RolePermission> permissions = new ArrayList<>();
                for (String module : ALL_MODULES) {
                    if (permMap.containsKey(module)) {
                        permissions.add(permMap.get(module));
                    } else {
                        RolePermission rp = new RolePermission();
                        rp.setModule(module);
                        rp.setCanView(false);
                        rp.setCanAdd(false);
                        rp.setCanEdit(false);
                        rp.setCanDelete(false);
                        permissions.add(rp);
                    }
                }
                Map<String, Object> data = new HashMap<>();
                data.put("role", role);
                data.put("permissions", permissions);
                response.put("code", 200);
                response.put("data", data);
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取角色详情失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    @SuppressWarnings("unchecked")
    public Map<String, Object> save(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long id = body.get("id") != null ? Long.valueOf(body.get("id").toString()) : null;
            String roleName = (String) body.get("roleName");
            String roleCode = (String) body.get("roleCode");
            String description = (String) body.get("description");
            List<Map<String, Object>> permissions = (List<Map<String, Object>>) body.get("permissions");

            Role role;
            if (id == null) {
                // 新增角色
                role = new Role();
                role.setRoleName(roleName);
                role.setRoleCode(roleCode);
                role.setDescription(description);
                role.setCreateTime(LocalDateTime.now());
                role.setUpdateTime(LocalDateTime.now());
                role.setDeleted(0);
                roleMapper.insert(role);
            } else {
                // 更新角色
                role = roleMapper.selectById(id);
                if (role == null || role.getDeleted() == 1) {
                    response.put("code", 404);
                    response.put("message", "角色不存在");
                    return response;
                }
                role.setRoleName(roleName);
                role.setRoleCode(roleCode);
                role.setDescription(description);
                role.setUpdateTime(LocalDateTime.now());
                roleMapper.updateById(role);

                // 删除该角色所有旧权限
                QueryWrapper<RolePermission> deleteWrapper = new QueryWrapper<>();
                deleteWrapper.eq("role_id", id);
                rolePermissionMapper.delete(deleteWrapper);
            }

            // 插入新的权限模板
            if (permissions != null) {
                for (Map<String, Object> permMap : permissions) {
                    RolePermission rp = new RolePermission();
                    rp.setRoleId(role.getId());
                    rp.setModule((String) permMap.get("module"));
                    rp.setCanView(getBooleanValue(permMap.get("canView")));
                    rp.setCanAdd(getBooleanValue(permMap.get("canAdd")));
                    rp.setCanEdit(getBooleanValue(permMap.get("canEdit")));
                    rp.setCanDelete(getBooleanValue(permMap.get("canDelete")));
                    rolePermissionMapper.insert(rp);
                }
            }

            response.put("code", 200);
            response.put("message", "保存成功");
            response.put("data", role);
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
            Role role = roleMapper.selectById(id);
            if (role != null) {
                role.setDeleted(1);
                role.setUpdateTime(LocalDateTime.now());
                roleMapper.updateById(role);
                // 删除该角色的权限模板
                QueryWrapper<RolePermission> permWrapper = new QueryWrapper<>();
                permWrapper.eq("role_id", id);
                rolePermissionMapper.delete(permWrapper);
            }
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/apply")
    public Map<String, Object> apply(@RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            Long roleId = Long.valueOf(body.get("roleId").toString());
            Long userId = Long.valueOf(body.get("userId").toString());

            // 查询角色的权限模板
            QueryWrapper<RolePermission> permWrapper = new QueryWrapper<>();
            permWrapper.eq("role_id", roleId);
            List<RolePermission> rolePermissions = rolePermissionMapper.selectList(permWrapper);

            if (rolePermissions.isEmpty()) {
                response.put("code", 400);
                response.put("message", "该角色没有配置权限模板");
                return response;
            }

            // 删除该用户所有旧权限
            QueryWrapper<UserPermission> deleteWrapper = new QueryWrapper<>();
            deleteWrapper.eq("user_id", userId);
            userPermissionMapper.delete(deleteWrapper);

            // 将角色权限模板复制到用户权限
            for (RolePermission rp : rolePermissions) {
                UserPermission up = new UserPermission();
                up.setUserId(userId);
                up.setModule(rp.getModule());
                up.setCanView(rp.getCanView());
                up.setCanAdd(rp.getCanAdd());
                up.setCanEdit(rp.getCanEdit());
                up.setCanDelete(rp.getCanDelete());
                userPermissionMapper.insert(up);
            }

            response.put("code", 200);
            response.put("message", "角色权限已应用到用户");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "应用角色权限失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/permissions/{roleId}")
    public Map<String, Object> getPermissions(@PathVariable Long roleId) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<RolePermission> wrapper = new QueryWrapper<>();
            wrapper.eq("role_id", roleId);
            List<RolePermission> dbPerms = rolePermissionMapper.selectList(wrapper);
            Map<String, RolePermission> permMap = new HashMap<>();
            for (RolePermission rp : dbPerms) {
                permMap.put(rp.getModule(), rp);
            }
            List<RolePermission> permissions = new ArrayList<>();
            for (String module : ALL_MODULES) {
                if (permMap.containsKey(module)) {
                    permissions.add(permMap.get(module));
                } else {
                    RolePermission rp = new RolePermission();
                    rp.setModule(module);
                    rp.setCanView(false);
                    rp.setCanAdd(false);
                    rp.setCanEdit(false);
                    rp.setCanDelete(false);
                    permissions.add(rp);
                }
            }
            response.put("code", 200);
            response.put("data", permissions);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取角色权限失败: " + e.getMessage());
        }
        return response;
    }

    private Boolean getBooleanValue(Object value) {
        if (value == null) return false;
        if (value instanceof Boolean) return (Boolean) value;
        return Boolean.valueOf(value.toString());
    }
}
