package com.example.projectmanagement.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.Product;
import com.example.projectmanagement.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/product-item")
public class ProductItemController {

    @Autowired
    private ProductMapper productMapper;

    @GetMapping("/list")
    public Map<String, Object> list() {
        Map<String, Object> response = new HashMap<>();
        try {
            QueryWrapper<Product> wrapper = new QueryWrapper<>();
            wrapper.eq("deleted", 0);
            wrapper.orderByDesc("create_time");
            List<Product> list = productMapper.selectList(wrapper);
            response.put("code", 200);
            response.put("data", list);
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取列表失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Product product = productMapper.selectById(id);
            if (product != null && product.getDeleted() == 0) {
                response.put("code", 200);
                response.put("data", product);
            } else {
                response.put("code", 404);
                response.put("message", "产品不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/save")
    public Map<String, Object> save(@RequestBody Product product) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (product.getId() == null) {
                product.setCreateTime(LocalDateTime.now());
                product.setUpdateTime(LocalDateTime.now());
                if (product.getDeleted() == null) product.setDeleted(0);
                if (product.getStatus() == null) product.setStatus("上架");
                productMapper.insert(product);
            } else {
                product.setUpdateTime(LocalDateTime.now());
                productMapper.updateById(product);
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
            Product product = productMapper.selectById(id);
            if (product != null) {
                product.setDeleted(1);
                product.setUpdateTime(LocalDateTime.now());
                productMapper.updateById(product);
            }
            response.put("code", 200);
            response.put("message", "删除成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "删除失败: " + e.getMessage());
        }
        return response;
    }
}
