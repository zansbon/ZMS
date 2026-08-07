package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("outing")
public class Outing {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String applicant;
    private String outingType;
    private String destination;
    private String reason;
    private String startTime;
    private String endTime;
    private String status;
    private Long approverId;
    private String approveRemark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
