package com.ruoyi.demospringai.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AiDocument {

    private Long id;

    private String content;

    private String summary;

    private Long adminId;

    private String adminName;

    private Integer chunkCount;

    private String vectorIds;

    private LocalDateTime createTime;
}