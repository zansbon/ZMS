package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("warranty_attachment")
public class WarrantyAttachment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long warrantyId;
    private Long logId;
    private String action;              // 关联的操作类型
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    private Integer deleted;
}
