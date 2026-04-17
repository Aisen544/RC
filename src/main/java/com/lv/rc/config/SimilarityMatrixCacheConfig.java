package com.lv.rc.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * ItemCF 相似度矩阵使用进程内 Caffeine 缓存，避免 Redis JSON 对嵌套 Map 整型键反序列化不一致。
 */
@Configuration
public class SimilarityMatrixCacheConfig {

    @Bean
    public CacheManager similarityMatrixCacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager("similarityMatrix");
        manager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(2, TimeUnit.HOURS)
                .maximumSize(4));
        return manager;
    }
}
