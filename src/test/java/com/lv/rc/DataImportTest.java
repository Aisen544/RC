package com.lv.rc;

import com.lv.rc.util.DataImporter;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;

/**
 * 数据导入测试类
 * 用于导入 MovieLens 100K 数据集
 */
@Slf4j
@SpringBootTest
public class DataImportTest {

    @Autowired
    private DataImporter dataImporter;

    /**
     * 测试导入用户数据
     */
    @Test
    public void testImportUsers() throws IOException {
        String filePath = "F:/JavaWEB/RC/data/ml-100k/u.user";
        dataImporter.importUsers(filePath);
    }

    /**
     * 测试导入电影数据
     */
    @Test
    public void testImportMovies() throws IOException {
        String filePath = "F:/JavaWEB/RC/data/ml-100k/u.item";
        dataImporter.importMovies(filePath);
    }

    /**
     * 测试导入评分数据
     */
    @Test
    public void testImportRatings() throws IOException {
        String filePath = "F:/JavaWEB/RC/data/ml-100k/u.data";
        dataImporter.importRatings(filePath);
    }

    /**
     * 测试更新电影评分
     */
    @Test
    public void testUpdateMovieRatings() {
        dataImporter.updateMovieRatings();
    }

    /**
     * 完整导入测试
     */
    @Test
    public void testImportAll() throws IOException {
        String basePath = "F:/JavaWEB/RC/data/ml-100k";
        dataImporter.importAll(basePath);
    }
}