package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("repair_flow_config")
public class RepairFlowConfig {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer stageOrder;        // 环节顺序：1、2、3
    private String stageName;          // 环节名称
    private String userIds;            // 环节人员ID列表，逗号分隔
    private String userNames;          // 环节人员名称列表，逗号分隔
    private Integer timeLimit;         // 时限（小时），0表示不限制
    private Integer maxTransferCount; // 最大转派次数，0表示不限制
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    private Integer deleted;
}
