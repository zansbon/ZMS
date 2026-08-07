package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.example.projectmanagement.entity.Customer;
import com.example.projectmanagement.entity.CustomerPerson;
import com.example.projectmanagement.mapper.CustomerMapper;
import com.example.projectmanagement.mapper.CustomerPersonMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private CustomerPersonMapper customerPersonMapper;

    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) String keyword) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Customer> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            if (keyword != null && !keyword.isEmpty()) {
                wrapper.like("customer_name", keyword);
            }
            wrapper.orderByDesc("create_time");
            List<Customer> list = customerMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/persons")
    public Map<String, Object> persons(@RequestParam Long customerId) {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<CustomerPerson> wrapper = new QueryWrapper<>();
            wrapper.eq("customer_id", customerId);
            wrapper.eq("deleted", 0);
            List<CustomerPerson> list = customerPersonMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取联系人列表失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Customer customer) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (customer.getId() != null) {
                customer.setUpdateTime(LocalDateTime.now());
                customerMapper.updateById(customer);
            } else {
                customer.setCreateTime(LocalDateTime.now());
                customer.setDeleted(0);
                customerMapper.insert(customer);
            }
            response.put("code", 200);
            response.put("message", "保存成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "保存失败: " + e.getMessage());
        }
        return response;
    }

    @DeleteMapping("/delete/{id}")
    public Map<String, Object> delete(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            UpdateWrapper<Customer> wrapper = new UpdateWrapper<>();
            wrapper.eq("id", id).set("deleted", 1);
            customerMapper.update(null, wrapper);
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}
