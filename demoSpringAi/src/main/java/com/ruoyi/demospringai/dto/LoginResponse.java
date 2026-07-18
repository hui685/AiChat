package com.ruoyi.demospringai.dto;

import lombok.Data;

@Data
public class LoginResponse {

    private Integer code;

    private String message;

    private UserInfo data;

    @Data
    public static class UserInfo {
        private Long userId;
        private String username;
    }

    public static LoginResponse success(Long userId, String username) {
        LoginResponse response = new LoginResponse();
        response.setCode(200);
        response.setMessage("登录成功");
        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(userId);
        userInfo.setUsername(username);
        response.setData(userInfo);
        return response;
    }

    public static LoginResponse error(String message) {
        LoginResponse response = new LoginResponse();
        response.setCode(400);
        response.setMessage(message);
        return response;
    }
}