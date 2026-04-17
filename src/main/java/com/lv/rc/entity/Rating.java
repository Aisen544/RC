package com.lv.rc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评分实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rating {

    /**
     * 评分ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Integer userId;

    /**
     * 电影ID
     */
    private Integer movieId;

    /**
     * 评分（0.5-5.0）
     */
    private BigDecimal rating;

    /**
     * 评分时间
     */
    private LocalDateTime timestamp;

    /**
     * 软删字段
     */
    private LocalDateTime deletedAt;
    private Integer deletedBy;
}