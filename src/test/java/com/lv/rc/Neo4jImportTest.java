package com.lv.rc;

import com.lv.rc.util.Neo4jDataImporter;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Neo4j 数据导入测试
 */
@Slf4j
@SpringBootTest
public class Neo4jImportTest {

    @Autowired
    private Neo4jDataImporter neo4jDataImporter;

    /**
     * 测试清空数据库
     */
    @Test
    public void testClearDatabase() {
        log.info("=== 测试清空 Neo4j 数据库 ===");
        neo4jDataImporter.clearDatabase();
        neo4jDataImporter.getStatistics();
    }

    /**
     * 测试导入所有数据
     */
    @Test
    public void testImportAll() {
        log.info("=== 测试导入所有数据到 Neo4j ===");
        
        // 清空数据库
        neo4jDataImporter.clearDatabase();
        
        // 导入所有数据
        neo4jDataImporter.importAll();
        
        // 显示统计信息
        neo4jDataImporter.getStatistics();
    }

    /**
     * 测试获取统计信息
     */
    @Test
    public void testGetStatistics() {
        log.info("=== 测试获取 Neo4j 统计信息 ===");
        neo4jDataImporter.getStatistics();
    }
}