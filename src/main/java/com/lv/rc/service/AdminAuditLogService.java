package com.lv.rc.service;

import java.util.Map;

public interface AdminAuditLogService {

    void log(Integer adminUserId, String action, String targetType, Long targetId, Map<String, Object> metadata, String ip);
}

