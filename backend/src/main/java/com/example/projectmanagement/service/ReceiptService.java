package com.example.projectmanagement.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.projectmanagement.entity.Receipt;
import com.example.projectmanagement.mapper.ReceiptMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ReceiptService {

    @Autowired
    private ReceiptMapper receiptMapper;

    public Page<Receipt> listPage(int current, int size, String keyword) {
        Page<Receipt> page = new Page<>(current, size);
        QueryWrapper<Receipt> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("project_name", keyword)
                    .or().like("contract_code", keyword)
                    .or().like("payer", keyword));
        }
        wrapper.orderByDesc("receipt_date");
        return receiptMapper.selectPage(page, wrapper);
    }

    public List<Receipt> listByProject(Long projectId) {
        QueryWrapper<Receipt> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        if (projectId != null) {
            wrapper.eq("project_id", projectId);
        }
        wrapper.orderByDesc("receipt_date");
        return receiptMapper.selectList(wrapper);
    }

    public BigDecimal sumByProject(Long projectId) {
        QueryWrapper<Receipt> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.eq("project_id", projectId);
        List<Receipt> list = receiptMapper.selectList(wrapper);
        return list.stream().map(Receipt::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Receipt getById(Long id) {
        return receiptMapper.selectById(id);
    }

    public boolean save(Receipt receipt) {
        receipt.setCreateTime(java.time.LocalDateTime.now());
        receipt.setUpdateTime(java.time.LocalDateTime.now());
        receipt.setDeleted(0);
        return receiptMapper.insert(receipt) > 0;
    }

    public boolean update(Receipt receipt) {
        receipt.setUpdateTime(java.time.LocalDateTime.now());
        return receiptMapper.updateById(receipt) > 0;
    }

    public boolean delete(Long id) {
        Receipt receipt = new Receipt();
        receipt.setId(id);
        receipt.setDeleted(1);
        receipt.setUpdateTime(java.time.LocalDateTime.now());
        return receiptMapper.updateById(receipt) > 0;
    }
}
