package com.example.projectmanagement.controller;

import com.example.projectmanagement.entity.User;
import com.example.projectmanagement.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> params) {
        Map<String, Object> response = new HashMap<>();
        try {
            String username = params.get("username");
            String password = params.get("password");
            String captchaKey = params.get("captchaKey");
            String captchaCode = params.get("captchaCode");

            if (captchaKey == null || captchaCode == null) {
                response.put("code", 400);
                response.put("message", "请输入验证码");
                return response;
            }

            if (!CaptchaController.verify(captchaKey, captchaCode)) {
                response.put("code", 400);
                response.put("message", "验证码错误或已过期");
                return response;
            }

            if (username == null || password == null) {
                response.put("code", 400);
                response.put("message", "用户名和密码不能为空");
                return response;
            }

            User user = userService.login(username, password);
            if (user != null) {
                response.put("code", 200);
                response.put("data", user);
                response.put("message", "登录成功");
            } else {
                response.put("code", 401);
                response.put("message", "用户名或密码错误");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "登录失败: " + e.getMessage());
        }
        return response;
    }

    @GetMapping("/user/{id}")
    public Map<String, Object> getUser(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User user = userService.getById(id);
            if (user != null) {
                response.put("code", 200);
                response.put("data", user);
            } else {
                response.put("code", 404);
                response.put("message", "用户不存在");
            }
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "获取用户失败: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/user/update")
    public Map<String, Object> updateUser(@RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        try {
            userService.updateById(user);
            response.put("code", 200);
            response.put("message", "更新成功");
        } catch (Exception e) {
            response.put("code", 500);
            response.put("message", "更新失败: " + e.getMessage());
        }
        return response;
    }
}
