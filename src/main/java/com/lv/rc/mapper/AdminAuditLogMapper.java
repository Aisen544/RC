package com.lv.rc.mapper;

import com.lv.rc.entity.AdminAuditLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface AdminAuditLogMapper {
    int insert(AdminAuditLog log);

    List<AdminAuditLog> findAdminPage(
            @Param("offset") int offset,
            @Param("size") int size,
            @Param("keyword") String keyword,
            @Param("adminUserId") Integer adminUserId,
            @Param("action") String action,
            @Param("targetType") String targetType,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("sortBy") String sortBy,
            @Param("sortOrder") String sortOrder
    );

    int countAdminPage(
            @Param("keyword") String keyword,
            @Param("adminUserId") Integer adminUserId,
            @Param("action") String action,
            @Param("targetType") String targetType,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    AdminAuditLog findById(@Param("id") Long id);
}

