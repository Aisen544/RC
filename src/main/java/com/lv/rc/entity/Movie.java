package com.lv.rc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 电影实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movie {

    /**
     * 电影ID
     */
    private Integer id;

    /**
     * 电影标题
     */
    private String title;

    /**
     * 上映日期
     */
    private LocalDate releaseDate;

    /**
     * 时长（分钟）
     */
    private Integer runtime;

    /**
     * 平均评分
     */
    private BigDecimal rating;

    /**
     * 评分人数
     */
    private Integer ratingCount;

    /**
     * 海报URL
     */
    private String posterUrl;

    /**
     * 电影简介
     */
    private String overview;

    /**
     * 数据来源（movielens/crawler）
     */
    private String source;

    /**
     * 导入时间
     */
    private LocalDateTime importedAt;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 推荐权重（用于推荐排序）
     */
    private Double priority;

    /**
     * 导演列表（用于知识图谱推荐）
     */
    private List<String> directors;

    /**
     * 演员列表（用于知识图谱推荐）
     */
    private List<String> actors;

    /**
     * 类型列表（用于知识图谱推荐）
     */
    private List<String> genres;
}