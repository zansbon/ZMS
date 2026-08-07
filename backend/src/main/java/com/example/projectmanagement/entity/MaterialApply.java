package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("material_apply")
public class MaterialApply {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String applicant;
    private Long projectId;
    private String projectName;
    private String docTypes;
    private String materials;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate applyDate;
    private String status;
    private Long approverId;
    private String approveRemark;
    private String watermarkedFiles;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
}
