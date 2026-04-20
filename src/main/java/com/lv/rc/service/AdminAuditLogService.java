package com.lv.rc.service;

import com.lv.rc.entity.AdminAuditLog;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface AdminAuditLogService {

    void log(Integer adminUserId, String action, String targetType, Long targetId, Map<String, Object> metadata, String ip);

    List<AdminAuditLog> findAdminPage(
            int page,
            int size,
            String keyword,
            Integer adminUserId,
            String action,
            String targetType,
            LocalDateTime startTime,
            LocalDateTime endTime,
            String sortBy,
            String sortOrder
    );

    int countAdminPage(
            String keyword,
            Integer adminUserId,
            String action,
            String targetType,
            LocalDateTime startTime,
            LocalDateTime endTime
    );

    AdminAuditLog findById(Long id);
}

