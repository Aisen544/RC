package com.lv.rc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 导演实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Director {

    /**
     * 导演ID
     */
    private Integer id;

    /**
     * 导演姓名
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
     * 简介
     */
    private String bio;

    /**
     * 电影ID（用于批量查询时的关联）
     */
    private Integer movieId;
}