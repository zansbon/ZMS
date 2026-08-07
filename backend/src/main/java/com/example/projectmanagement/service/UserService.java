package com.example.projectmanagement.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.example.projectmanagement.entity.User;
import com.example.projectmanagement.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    public User login(String username, String password) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        wrapper.eq("password", password);
        wrapper.eq("deleted", 0);
        wrapper.eq("status", 1);
        wrapper.last("LIMIT 1");
        return userMapper.selectOne(wrapper);
    }

    public User getById(Long id) {
        return userMapper.selectById(id);
    }

    public void updateById(User user) {
        userMapper.updateById(user);
    }
}
