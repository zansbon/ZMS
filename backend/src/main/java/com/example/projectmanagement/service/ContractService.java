package com.example.projectmanagement.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.projectmanagement.entity.Contract;
import com.example.projectmanagement.mapper.ContractMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContractService {

    @Autowired
    private ContractMapper contractMapper;

    public Page<Contract> listPage(int current, int size, String keyword, String contractType) {
        Page<Contract> page = new Page<>(current, size);
        QueryWrapper<Contract> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        if (contractType != null && !contractType.isEmpty()) {
            wrapper.eq("contract_type", contractType);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("contract_name", keyword)
                    .or().like("contract_code", keyword)
                    .or().like("project_name", keyword));
        }
        wrapper.orderByDesc("create_time");
        return contractMapper.selectPage(page, wrapper);
    }

    public List<Contract> listAll() {
        QueryWrapper<Contract> wrapper = new QueryWrapper<>();
        wrapper.eq("deleted", 0);
        wrapper.orderByDesc("create_time");
        return contractMapper.selectList(wrapper);
    }

    public Contract getById(Long id) {
        return contractMapper.selectById(id);
    }

    public boolean save(Contract contract) {
        contract.setCreateTime(java.time.LocalDateTime.now());
        contract.setUpdateTime(java.time.LocalDateTime.now());
        contract.setDeleted(0);
        return contractMapper.insert(contract) > 0;
    }

    public boolean update(Contract contract) {
        contract.setUpdateTime(java.time.LocalDateTime.now());
        return contractMapper.updateById(contract) > 0;
    }

    public boolean delete(Long id) {
        Contract contract = new Contract();
        contract.setId(id);
        contract.setDeleted(1);
        contract.setUpdateTime(java.time.LocalDateTime.now());
        return contractMapper.updateById(contract) > 0;
    }
}
