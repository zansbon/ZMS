package com.example.projectmanagement.controller;

import com.example.projectmanagement.entity.Expense;
import com.example.projectmanagement.entity.Payment;
import com.example.projectmanagement.entity.Receipt;
import com.example.projectmanagement.mapper.ExpenseMapper;
import com.example.projectmanagement.mapper.PaymentMapper;
import com.example.projectmanagement.mapper.ReceiptMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/invoice")
public class InvoiceController {

    @Autowired
    private ReceiptMapper receiptMapper;

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private ExpenseMapper expenseMapper;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam String month) {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> result = new ArrayList<>();

        try {
            // 1. 财务-收入管理（收款）- 收入票
            List<Receipt> receipts = receiptMapper.selectList(null);
            for (Receipt receipt : receipts) {
                if (receipt.getReceiptDate() != null && 
                    receipt.getReceiptDate().toString().startsWith(month)) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("category", "财务");
                    item.put("type", "收入票");
                    item.put("sourceType", "收入管理");
                    item.put("date", receipt.getReceiptDate().toString());
                    item.put("amount", receipt.getAmount());
                    item.put("party", receipt.getPayer());
                    item.put("projectName", receipt.getProjectName());
                    item.put("description", receipt.getDescription());
                    item.put("invoiceUrl", ""); // 收款一般没有发票URL
                    item.put("receiptUrl", "");
                    result.add(item);
                }
            }

            // 2. 财务-支出管理（付款）- 支出票
            List<Payment> payments = paymentMapper.selectList(null);
            for (Payment payment : payments) {
                if (payment.getPaymentDate() != null && 
                    payment.getPaymentDate().toString().startsWith(month)) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("category", "财务");
                    item.put("type", "支出票");
                    item.put("sourceType", "支出管理");
                    item.put("date", payment.getPaymentDate().toString());
                    item.put("amount", payment.getAmount());
                    item.put("party", payment.getPayee());
                    item.put("projectName", payment.getProjectName());
                    item.put("description", payment.getDescription());
                    item.put("invoiceUrl", "");
                    item.put("receiptUrl", "");
                    result.add(item);
                }
            }

            // 3. 报账-发票/收据 - 支出票
            List<Expense> expenses = expenseMapper.selectList(null);
            for (Expense expense : expenses) {
                if (expense.getExpenseDate() != null && 
                    expense.getExpenseDate().startsWith(month)) {
                    // 发票
                    if (expense.getInvoiceUrl() != null && !expense.getInvoiceUrl().isEmpty()) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("category", "报账");
                        item.put("type", "支出票");
                        item.put("sourceType", "报账-发票");
                        item.put("date", expense.getExpenseDate());
                        item.put("amount", expense.getAmount());
                        item.put("party", expense.getApplicant());
                        item.put("projectName", "");
                        item.put("description", expense.getExpenseDescription());
                        item.put("invoiceUrl", expense.getInvoiceUrl());
                        item.put("receiptUrl", expense.getReceiptUrl());
                        result.add(item);
                    }
                    // 收据
                    if (expense.getReceiptUrl() != null && !expense.getReceiptUrl().isEmpty()) {
                        Map<String, Object> item = new HashMap<>();
                        item.put("category", "报账");
                        item.put("type", "支出票");
                        item.put("sourceType", "报账-收据");
                        item.put("date", expense.getExpenseDate());
                        item.put("amount", expense.getAmount());
                        item.put("party", expense.getApplicant());
                        item.put("projectName", "");
                        item.put("description", expense.getExpenseDescription());
                        item.put("invoiceUrl", "");
                        item.put("receiptUrl", expense.getReceiptUrl());
                        result.add(item);
                    }
                }
            }

            // 按日期排序
            result.sort((a, b) -> b.get("date").toString().compareTo(a.get("date").toString()));

            response.put("code", 200);
            response.put("data", result);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取发票数据失败: " + e.getMessage());
        }

        return response;
    }
}
