package com.lv.rc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 电影评论实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    private Long id;
    private Integer userId;
    private Integer movieId;
    private String content;
    private LocalDateTime createdAt;

    /** 软删字段 */
    private LocalDateTime deletedAt;
    private Integer deletedBy;

    /** 展示用：用户昵称（联表） */
    private String userNickname;
}
