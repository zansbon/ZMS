package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("notebook")
public class Notebook {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;           // 标题
    private String content;         // 内容(支持换行)
    private Long userId;            // 创建人用户ID
    private String userName;        // 创建人用户名
    private String attachments;     // 附件(JSON格式,[{"url":"","name":""}])
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDateTime createDate; // 入库日期
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    private Integer deleted;
}
