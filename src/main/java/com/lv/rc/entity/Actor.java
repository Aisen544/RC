package com.lv.rc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 演员实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Actor {

    /**
     * 演员ID
     */
    private Integer id;

    /**
     * 演员姓名
     */
    private String name;

    /**
     * 出生日期
     */
    private LocalDate birthDate;

    /**
     * 国籍
     */
    private String nationality;

    /**
     * 性别
     */
    private String gender;

    /**
     * 简介
     */
    private String bio;

    /**
     * 软删字段
     */
    private LocalDateTime deletedAt;
    private Integer deletedBy;

    /**
     * 电影ID（用于批量查询时的关联）
     */
    private Integer movieId;
}