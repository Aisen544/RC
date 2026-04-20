package com.lv.rc.service.impl;

import com.google.gson.Gson;
import com.lv.rc.entity.AdminAuditLog;
import com.lv.rc.mapper.AdminAuditLogMapper;
import com.lv.rc.service.AdminAuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Array;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminAuditLogServiceImpl implements AdminAuditLogService {

    private final Gson gson = new Gson();

    @Autowired
    private AdminAuditLogMapper adminAuditLogMapper;

    @Override
    public void log(Integer adminUserId, String action, String targetType, Long targetId, Map<String, Object> metadata, String ip) {
        Map<String, Object> safeMeta = normalizeMetadataMap(metadata);

        AdminAuditLog log = new AdminAuditLog();
        log.setAdminUserId(adminUserId);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setMetadata(gson.toJson(safeMeta));
        log.setIp(ip);
        adminAuditLogMapper.insert(log);
    }

    @Override
    public List<AdminAuditLog> findAdminPage(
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
    ) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.max(size, 1);
        int offset = (safePage - 1) * safeSize;
        return adminAuditLogMapper.findAdminPage(
                offset,
                safeSize,
                keyword,
                adminUserId,
                action,
                targetType,
                startTime,
                endTime,
                sortBy,
                sortOrder
        );
    }

    @Override
    public int countAdminPage(
            String keyword,
            Integer adminUserId,
            String action,
            String targetType,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        return adminAuditLogMapper.countAdminPage(
                keyword,
                adminUserId,
                action,
                targetType,
                startTime,
                endTime
        );
    }

    @Override
    public AdminAuditLog findById(Long id) {
        return adminAuditLogMapper.findById(id);
    }

    private Map<String, Object> normalizeMetadataMap(Map<String, Object> metadata) {
        Map<String, Object> normalized = new HashMap<>();
        if (metadata == null) {
            return normalized;
        }
        for (Map.Entry<String, Object> entry : metadata.entrySet()) {
            normalized.put(entry.getKey(), normalizeValue(entry.getValue()));
        }
        return normalized;
    }

    private Object normalizeValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String || value instanceof Number || value instanceof Boolean) {
            return value;
        }
        if (value instanceof TemporalAccessor) {
            return value.toString();
        }
        if (value instanceof Map<?, ?> valueMap) {
            Map<String, Object> result = new HashMap<>();
            for (Map.Entry<?, ?> entry : valueMap.entrySet()) {
                result.put(String.valueOf(entry.getKey()), normalizeValue(entry.getValue()));
            }
            return result;
        }
        if (value instanceof Iterable<?> iterable) {
            List<Object> result = new ArrayList<>();
            for (Object item : iterable) {
                result.add(normalizeValue(item));
            }
            return result;
        }
        Class<?> clazz = value.getClass();
        if (clazz.isArray()) {
            int length = Array.getLength(value);
            List<Object> result = new ArrayList<>(length);
            for (int i = 0; i < length; i++) {
                result.add(normalizeValue(Array.get(value, i)));
            }
            return result;
        }
        // 避免 Gson 反射不可访问字段（如 java.time 内部字段）导致序列化异常
        return String.valueOf(value);
    }
}

