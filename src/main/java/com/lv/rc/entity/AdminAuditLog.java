package com.lv.rc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 管理员审计日志实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminAuditLog {
    private Long id;
    private Integer adminUserId;
    private String adminUsername;
    private String action;
    private String targetType;
    private Long targetId;
    private String metadata;
    private String ip;
    private LocalDateTime createdAt;
}

