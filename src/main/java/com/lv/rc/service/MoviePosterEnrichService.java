package com.lv.rc.service;

/**
 * 电影海报补全服务
 */
public interface MoviePosterEnrichService {

    /**
     * 为没有海报的电影批量补全海报地址
     *
     * @param limit 本次最多处理的电影数量
     * @return 实际更新的电影数量
     */
    int enrichMissingPosters(int limit);
}

