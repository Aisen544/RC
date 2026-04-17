package com.lv.rc.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户收藏实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Favorite {

    private Integer id;
    private Integer userId;
    private Integer movieId;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;
    private Integer deletedBy;
}
