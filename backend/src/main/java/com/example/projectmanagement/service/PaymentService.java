package com.example.projectmanagement.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.projectmanagement.entity.Payment;
import com.example.projectmanagement.mapper.PaymentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentService {

    @Autowired
    private PaymentMapper paymentMapper;

    public Page<Payment> listPage(int current, int size, String keyword) {
        Page<Payment> page = new Page<>(current, size);
        QueryWrapper<Payment> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("project_name", keyword)
                    .or().like("contract_code", keyword)
                    .or().like("payee", keyword));
        }
        wrapper.orderByDesc("payment_date");
        return paymentMapper.selectPage(page, wrapper);
    }

    public List<Payment> listByProject(Long projectId) {
        QueryWrapper<Payment> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        if (projectId != null) {
            wrapper.eq("project_id", projectId);
        }
        wrapper.orderByDesc("payment_date");
        return paymentMapper.selectList(wrapper);
    }

    public BigDecimal sumByProject(Long projectId) {
        QueryWrapper<Payment> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.eq("project_id", projectId);
        List<Payment> list = paymentMapper.selectList(wrapper);
        return list.stream().map(Payment::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Payment getById(Long id) {
        return paymentMapper.selectById(id);
    }

    public boolean save(Payment payment) {
        payment.setCreateTime(java.time.LocalDateTime.now());
        payment.setUpdateTime(java.time.LocalDateTime.now());
        payment.setDeleted(0);
        return paymentMapper.insert(payment) > 0;
    }

    public boolean update(Payment payment) {
        payment.setUpdateTime(java.time.LocalDateTime.now());
        return paymentMapper.updateById(payment) > 0;
    }

    public boolean delete(Long id) {
        Payment payment = new Payment();
        payment.setId(id);
        payment.setDeleted(1);
        payment.setUpdateTime(java.time.LocalDateTime.now());
        return paymentMapper.updateById(payment) > 0;
    }
}
