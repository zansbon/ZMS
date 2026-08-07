package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("warranty_log")
public class WarrantyLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long warrantyId;
    private String orderNo;
    private String action;              // 操作类型：提单、派单、回单、转派申请、转派审批通过、转派审批驳回、挂单、恢复工单、评价
    private String actionDetail;        // 操作详情
    private Long operatorUserId;
    private String operatorUserName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
