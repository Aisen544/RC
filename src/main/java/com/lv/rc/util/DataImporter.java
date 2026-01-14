package com.lv.rc.util;

import com.lv.rc.entity.*;
import com.lv.rc.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * MovieLens 数据导入工具
 * 用于导入 MovieLens 100K 数据集
 */
@Slf4j
@Component
public class DataImporter {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private RatingMapper ratingMapper;

    @Autowired
    private GenreMapper genreMapper;

    @Autowired
    private DirectorMapper directorMapper;

    @Autowired
    private ActorMapper actorMapper;

    // 电影类型映射（MovieLens 类型ID -> 数据库类型ID）
    private static final Map<Integer, String> GENRE_MAP = new HashMap<>();
    static {
        GENRE_MAP.put(0, "Unknown");
        GENRE_MAP.put(1, "Action");
        GENRE_MAP.put(2, "Adventure");
        GENRE_MAP.put(3, "Animation");
        GENRE_MAP.put(4, "Children");
        GENRE_MAP.put(5, "Comedy");
        GENRE_MAP.put(6, "Crime");
        GENRE_MAP.put(7, "Documentary");
        GENRE_MAP.put(8, "Drama");
        GENRE_MAP.put(9, "Fantasy");
        GENRE_MAP.put(10, "Film-Noir");
        GENRE_MAP.put(11, "Horror");
        GENRE_MAP.put(12, "Musical");
        GENRE_MAP.put(13, "Mystery");
        GENRE_MAP.put(14, "Romance");
        GENRE_MAP.put(15, "Sci-Fi");
        GENRE_MAP.put(16, "Thriller");
        GENRE_MAP.put(17, "War");
        GENRE_MAP.put(18, "Western");
    }

    /**
     * 导入用户数据
     * 格式：用户ID | 年龄 | 性别 | 职业 | 邮编
     */
    public void importUsers(String filePath) throws IOException {
        log.info("开始导入用户数据: {}", filePath);

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    User user = new User();
                    user.setId(Integer.parseInt(parts[0]));
                    user.setUsername("user_" + parts[0]); // 生成用户名
                    user.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi"); // 默认密码
                    user.setEmail("user" + parts[0] + "@example.com");
                    user.setNickname("用户" + parts[0]);
                    user.setCreatedAt(LocalDateTime.now());
                    user.setUpdatedAt(LocalDateTime.now());

                    userMapper.insert(user);
                    count++;

                    if (count % 100 == 0) {
                        log.info("已导入 {} 个用户", count);
                    }
                }
            }
        }

        log.info("用户数据导入完成，共导入 {} 个用户", count);
    }

    /**
     * 导入电影数据
     * 格式：电影ID | 标题 | 发行日期 | 视频发行日期 | IMDb URL | 未知 | Action | Adventure | ... | Western
     */
    public void importMovies(String filePath) throws IOException {
        log.info("开始导入电影数据: {}", filePath);

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 24) {
                    Movie movie = new Movie();
                    movie.setId(Integer.parseInt(parts[0]));
                    movie.setTitle(parts[1]);

                    // 解析发行日期
                    if (!parts[2].isEmpty()) {
                        String[] dateParts = parts[2].split("-");
                        if (dateParts.length == 3) {
                            try {
                                movie.setReleaseDate(LocalDate.of(
                                    Integer.parseInt(dateParts[2]),
                                    Integer.parseInt(dateParts[0]),
                                    Integer.parseInt(dateParts[1])
                                ));
                            } catch (NumberFormatException e) {
                                log.warn("日期解析失败: {}", parts[2]);
                            }
                        }
                    }

                    movie.setRating(null); // 初始评分为空
                    movie.setRatingCount(0);
                    movie.setSource("movielens");
                    movie.setImportedAt(LocalDateTime.now());
                    movie.setCreatedAt(LocalDateTime.now());
                    movie.setUpdatedAt(LocalDateTime.now());

                    movieMapper.insert(movie);

                    // 解析类型（从第5个字段开始）
                    List<Integer> genreIds = new ArrayList<>();
                    for (int i = 5; i < parts.length; i++) {
                        if (parts[i].equals("1")) {
                            String genreName = GENRE_MAP.get(i - 5);
                            if (genreName != null) {
                                Genre genre = genreMapper.findByName(genreName);
                                if (genre != null) {
                                    genreIds.add(genre.getId());
                                }
                            }
                        }
                    }

                    // 插入电影类型关联
                    if (!genreIds.isEmpty()) {
                        genreMapper.batchInsertMovieGenre(movie.getId(), genreIds);
                    }

                    count++;

                    if (count % 100 == 0) {
                        log.info("已导入 {} 部电影", count);
                    }
                }
            }
        }

        log.info("电影数据导入完成，共导入 {} 部电影", count);
    }

    /**
     * 导入评分数据
     * 格式：用户ID | 电影ID | 评分 | 时间戳
     */
    public void importRatings(String filePath) throws IOException {
        log.info("开始导入评分数据: {}", filePath);

        int count = 0;
        List<Rating> batch = new ArrayList<>();
        final int BATCH_SIZE = 1000;

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\t");
                if (parts.length >= 4) {
                    Rating rating = new Rating();
                    rating.setUserId(Integer.parseInt(parts[0]));
                    rating.setMovieId(Integer.parseInt(parts[1]));
                    rating.setRating(java.math.BigDecimal.valueOf(Double.parseDouble(parts[2])));
                    rating.setTimestamp(LocalDateTime.now());

                    batch.add(rating);
                    count++;

                    if (batch.size() >= BATCH_SIZE) {
                        ratingMapper.batchInsert(batch);
                        batch.clear();
                        log.info("已导入 {} 条评分", count);
                    }
                }
            }
        }

        // 插入剩余的评分
        if (!batch.isEmpty()) {
            ratingMapper.batchInsert(batch);
        }

        log.info("评分数据导入完成，共导入 {} 条评分", count);
    }

    /**
     * 更新电影平均评分
     */
    public void updateMovieRatings() {
        log.info("开始更新电影平均评分");

        List<Movie> movies = movieMapper.findAll();
        int count = 0;

        for (Movie movie : movies) {
            Double avgRating = ratingMapper.getAverageRating(movie.getId());
            Integer ratingCount = ratingMapper.countByMovieId(movie.getId());

            if (avgRating != null && ratingCount > 0) {
                movieMapper.updateRating(movie.getId(), avgRating, ratingCount);
                count++;

                if (count % 100 == 0) {
                    log.info("已更新 {} 部电影的评分", count);
                }
            }
        }

        log.info("电影评分更新完成，共更新 {} 部电影", count);
    }

    /**
     * 完整导入流程
     */
    public void importAll(String basePath) throws IOException {
        log.info("========== 开始导入 MovieLens 数据 ==========");

        // 导入用户
        importUsers(basePath + "/u.user");

        // 导入电影
        importMovies(basePath + "/u.item");

        // 导入评分
        importRatings(basePath + "/u.data");

        // 更新电影评分
        updateMovieRatings();

        log.info("========== MovieLens 数据导入完成 ==========");
    }
}
