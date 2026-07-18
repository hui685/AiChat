package com.ruoyi.demospringai.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SysAdmin {

    private Long id;

    private String username;

    private String password;

    private String realName;

    private String role;

    private Integer status;

    private LocalDateTime lastLoginTime;

    private String lastLoginIp;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}