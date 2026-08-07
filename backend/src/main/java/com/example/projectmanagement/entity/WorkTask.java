package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("work_task")
public class WorkTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;           // 交办事务标题
    private String content;         // 内容
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private LocalDateTime deadline; // 时限(截至日期)
    private String progress;        // 进展
    private Integer completed;      // 已办(0-未办, 1-已办)
    private Long assignToUserId;    // 分配给员工的用户ID
    private String assignToUserName;// 分配给员工的用户名
    private Long createUserId;      // 创建人(管理员)ID
    private String createUserName;  // 创建人(管理员)名称
    private String attachments;    // 附件(JSON格式,[{"url":"","name":""}])
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submitTime; // 提交时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    private Integer deleted;
}
