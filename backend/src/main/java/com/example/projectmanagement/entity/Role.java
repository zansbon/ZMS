package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_role")
public class Role {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String roleName;       // 角色名称，如 管理员、财务人员、技术人员等
    private String roleCode;       // 角色编码，如 admin、finance、tech、sales
    private String description;    // 角色描述
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
