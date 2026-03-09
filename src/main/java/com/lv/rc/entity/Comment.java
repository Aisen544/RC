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

    /** 展示用：用户昵称（联表） */
    private String userNickname;
}
