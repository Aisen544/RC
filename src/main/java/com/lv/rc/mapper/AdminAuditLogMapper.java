package com.lv.rc.mapper;

import com.lv.rc.entity.AdminAuditLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdminAuditLogMapper {
    int insert(AdminAuditLog log);
}

