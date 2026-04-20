package com.lv.rc.mapper;

import com.lv.rc.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper {

    /**
     * 根据ID查询用户
     */
    User findById(@Param("id") Integer id);

    /**
     * 根据用户名查询用户
     */
    User findByUsername(@Param("username") String username);

    /**
     * 根据邮箱查询用户
     */
    User findByEmail(@Param("email") String email);

    /**
     * 插入用户
     */
    int insert(User user);

    /**
     * 更新用户
     */
    int update(User user);

    /**
     * 删除用户
     */
    int deleteById(@Param("id") Integer id);

    /**
     * 查询所有用户
     */
    List<User> findAll();

    /**
     * 分页查询用户（按创建时间倒序）
     */
    List<User> findPage(@Param("offset") Integer offset, @Param("size") Integer size);

    /**
     * 管理后台分页查询
     */
    List<User> findAdminPage(
            @Param("offset") Integer offset,
            @Param("size") Integer size,
            @Param("keyword") String keyword,
            @Param("sortBy") String sortBy,
            @Param("sortOrder") String sortOrder,
            @Param("includeDeleted") Boolean includeDeleted,
            @Param("role") String role,
            @Param("isDisabled") Boolean isDisabled,
            @Param("createdStart") LocalDateTime createdStart,
            @Param("createdEnd") LocalDateTime createdEnd
    );

    /**
     * 管理后台分页总数
     */
    int countAdminPage(
            @Param("keyword") String keyword,
            @Param("includeDeleted") Boolean includeDeleted,
            @Param("role") String role,
            @Param("isDisabled") Boolean isDisabled,
            @Param("createdStart") LocalDateTime createdStart,
            @Param("createdEnd") LocalDateTime createdEnd
    );

    /**
     * 统计用户总数
     */
    int count();

    /**
     * 统计指定时间后新增用户数（按 user.created_at）
     */
    int countNewUsersSince(@Param("since") LocalDateTime since);
}