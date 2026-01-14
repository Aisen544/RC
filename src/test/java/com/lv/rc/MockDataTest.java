package com.lv.rc;

import com.lv.rc.util.MockDataGenerator;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 模拟数据生成测试类
 */
@Slf4j
@SpringBootTest
public class MockDataTest {

    @Autowired
    private MockDataGenerator mockDataGenerator;

    /**
     * 生成小规模测试数据（快速测试用）
     */
    @Test
    public void testGenerateSmallScale() {
        log.info("开始生成小规模测试数据...");
        mockDataGenerator.generateUsers(50);
        mockDataGenerator.generateMovies(50);
        mockDataGenerator.generateRatings(50, 50, 15);
        mockDataGenerator.updateMovieRatings();
        log.info("小规模测试数据生成完成！");
    }

    /**
     * 生成完整模拟数据
     */
    @Test
    public void testGenerateAll() {
        mockDataGenerator.generateAll();
    }

    /**
     * 生成大规模模拟数据（接近 MovieLens 100K）
     * 注意：此操作可能需要几分钟时间
     */
    @Test
    public void testGenerateLargeScale() {
        mockDataGenerator.generateLargeScale();
    }
}