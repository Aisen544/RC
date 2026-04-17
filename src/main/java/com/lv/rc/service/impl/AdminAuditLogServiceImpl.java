package com.lv.rc.service.impl;

import com.google.gson.Gson;
import com.lv.rc.entity.AdminAuditLog;
import com.lv.rc.mapper.AdminAuditLogMapper;
import com.lv.rc.service.AdminAuditLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminAuditLogServiceImpl implements AdminAuditLogService {

    private final Gson gson = new Gson();

    @Autowired
    private AdminAuditLogMapper adminAuditLogMapper;

    @Override
    public void log(Integer adminUserId, String action, String targetType, Long targetId, Map<String, Object> metadata, String ip) {
        Map<String, Object> safeMeta = metadata == null ? new HashMap<>() : metadata;

        AdminAuditLog log = new AdminAuditLog();
        log.setAdminUserId(adminUserId);
        log.setAction(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setMetadata(gson.toJson(safeMeta));
        log.setIp(ip);
        adminAuditLogMapper.insert(log);
    }
}

