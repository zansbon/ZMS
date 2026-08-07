package com.example.projectmanagement.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("expense")
public class Expense {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String applicant;
    private String expenseType;
    private BigDecimal amount;
    private String expenseDescription;
    private String expenseDate;
    private String expenseStatus;
    private Long approverId;
    private String approveRemark;
    private String invoiceUrl;
    private String invoiceUrl2;
    private String invoiceUrl3;
    private String receiptUrl;
    private String receiptUrl2;
    private String receiptUrl3;
    private String paymentUrl;
    private String paymentUrl2;
    private String paymentUrl3;
    private LocalDateTime createTime;
}
