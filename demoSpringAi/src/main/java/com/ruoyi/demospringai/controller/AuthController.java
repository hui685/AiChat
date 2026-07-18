package com.ruoyi.demospringai.controller;

import com.ruoyi.demospringai.dto.LoginRequest;
import com.ruoyi.demospringai.dto.LoginResponse;
import com.ruoyi.demospringai.entity.SysUser;
import com.ruoyi.demospringai.mapper.SysUserMapper;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final SysUserMapper sysUserMapper;

    public AuthController(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return LoginResponse.error("用户名或密码不能为空");
        }

        SysUser user = sysUserMapper.selectUserByUsername(request.getUsername());
        if (user == null) {
            return LoginResponse.error("用户不存在");
        }

        if (!request.getPassword().equals(user.getPassword())) {
            return LoginResponse.error("密码错误");
        }

        if (user.getStatus() != null && user.getStatus() == 0) {
            return LoginResponse.error("用户已禁用");
        }

        return LoginResponse.success(user.getId(), user.getUsername());
    }

    @PostMapping("/register")
    public LoginResponse register(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getPassword() == null) {
            return LoginResponse.error("用户名或密码不能为空");
        }

        if (request.getUsername().length() < 2) {
            return LoginResponse.error("用户名至少需要2个字符");
        }

        if (request.getPassword().length() < 6) {
            return LoginResponse.error("密码至少需要6个字符");
        }

        SysUser existingUser = sysUserMapper.selectUserByUsername(request.getUsername());
        if (existingUser != null) {
            return LoginResponse.error("用户名已存在");
        }

        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        sysUserMapper.insertUser(user);

        return LoginResponse.success(user.getId(), user.getUsername());
    }
}