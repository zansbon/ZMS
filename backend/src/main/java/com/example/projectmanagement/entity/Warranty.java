package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("warranty")
public class Warranty {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;              // 工单编号（唯一）
    private String orderType;            // 工单类型：安装工单、维修工单
    private String serialNo;             // 设备串号
    private String plateNo;              // 车牌号
    private String customerName;         // 客户名称
    private String contactPhone;         // 联系电话
    private String customerAddress;      // 客户地址
    private String faultDescription;    // 故障/安装需求描述
    private String status;               // 状态：待安装/维修、转派待审批、挂单状态、待评价、竣工
    private Long createUserId;           // 接单人（创建人）ID
    private String createUserName;       // 接单人名称
    private Long assignToUserId;         // 当前维修人员ID
    private String assignToUserName;     // 当前维修人员名称
    private String handleResult;        // 回单结果：故障修复成功、无法修复
    private String handleContent;       // 处理过程/方案/详情
    private Integer rating;             // 质检评分：1-5
    private String ratingComment;       // 评价内容
    private String hangReason;          // 挂单原因
    private String hangEstimateTime;    // 预计恢复处理时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime hangTime;     // 挂单时间
    private String transferReason;      // 转派原因
    private Long transferToUserId;       // 转派目标人员ID
    private String transferToUserName;   // 转派目标人员名称
    private Integer transferCount;     // 已转派次数
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime assignTime;  // 派单时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime handleTime;  // 回单时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime returnTime;   // 恢复时间（从挂单恢复）
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime closeTime;    // 竣工时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    private Integer deleted;
}
