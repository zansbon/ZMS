package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("offline_expense")
public class OfflineExpense {
    @TableId(type = IdType.AUTO)
    private Long id;
    private BigDecimal amount;
    private String mainCategory;
    private String subCategory;
    private String remark;
    private String processImage1;
    private String processImage2;
    private String paymentImage1;
    private String paymentImage2;
    private String invoiceUrl;
    private String invoiceUrl2;
    private String invoiceUrl3;
    private String receiptUrl;
    private String receiptUrl2;
    private String receiptUrl3;
    private String paymentUrl;
    private String paymentUrl2;
    private String paymentUrl3;
    private String projectName;
    private Long userId;
    private String userName;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    private Integer deleted;
}
