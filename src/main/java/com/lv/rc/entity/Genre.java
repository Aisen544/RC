package com.lv.rc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 电影类型实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Genre {

    /**
     * 类型ID
     */
    private Integer id;

    /**
     * 类型名称
     */
    private String name;

    /**
     * 类型描述
     */
    private String description;

    /**
     * 电影ID（用于批量查询时的关联）
     */
    private Integer movieId;
}