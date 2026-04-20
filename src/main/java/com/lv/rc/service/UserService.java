package com.lv.rc.service;

import com.lv.rc.entity.User;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 根据ID查询用户
     */
    User findById(Integer id);

    /**
     * 根据用户名查询用户
     */
    User findByUsername(String username);

    /**
     * 根据邮箱查询用户
     */
    User findByEmail(String email);

    /**
     * 创建用户
     */
    User create(User user);

    /**
     * 更新用户
     */
    User update(User user);

    /**
     * 删除用户
     */
    boolean deleteById(Integer id);

    /**
     * 查询所有用户
     */
    List<User> findAll();

    /**
     * 分页查询
     */
    List<User> findPage(Integer offset, Integer size);

    /**
     * 统计用户总数
     */
    int count();

    /**
     * 统计指定时间后新增用户数（按 user.created_at）
     */
    int countNewUsersSince(LocalDateTime since);

    /**
     * 检查用户名是否存在
     */
    boolean existsByUsername(String username);

    /**
     * 检查邮箱是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 用户注册
     */
    User register(String username, String password, String email, String nickname);

    /**
     * 用户登录
     */
    User login(String username, String password);
}