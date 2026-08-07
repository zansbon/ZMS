package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("quote_project")
public class QuoteProject {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer projectNo;
    private String projectName;
    private String customerName;
    private String quoteUnit;
    private BigDecimal quoteAmount;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate quoteDate;
    private String remark;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    private Integer deleted;
}
