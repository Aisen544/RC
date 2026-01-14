package com.lv.rc.util;

import com.lv.rc.entity.*;
import com.lv.rc.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 模拟数据生成器
 * 用于生成测试数据，替代 MovieLens 数据集
 */
@Slf4j
@Component
public class MockDataGenerator {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private RatingMapper ratingMapper;

    @Autowired
    private GenreMapper genreMapper;

    // 模拟电影标题
    private static final String[] MOVIE_TITLES = {
        "肖申克的救赎", "霸王别姬", "阿甘正传", "泰坦尼克号", "这个杀手不太冷",
        "美丽人生", "千与千寻", "辛德勒的名单", "盗梦空间", "忠犬八公的故事",
        "机器人总动员", "三傻大闹宝莱坞", "放牛班的春天", "大话西游", "楚门的世界",
        "教父", "龙猫", "当幸福来敲门", "乱世佳人", "海上钢琴师"
    };

    // 模拟导演
    private static final String[] DIRECTORS = {
        "弗兰克·德拉邦特", "陈凯歌", "罗伯特·泽米吉斯", "詹姆斯·卡梅隆", "吕克·贝松",
        "罗伯托·贝尼尼", "宫崎骏", "史蒂文·斯皮尔伯格", "克里斯托弗·诺兰", "莱塞·霍尔斯道姆",
        "安德鲁·斯坦顿", "拉吉库马尔·希拉尼", "克里斯托夫·巴拉蒂", "周星驰", "彼得·威尔",
        "弗朗西斯·福特·科波拉", "宫崎骏", "加布里尔·穆奇诺", "维克多·弗莱明", "朱塞佩·托纳多雷"
    };

    // 模拟演员
    private static final String[] ACTORS = {
        "蒂姆·罗宾斯", "张国荣", "汤姆·汉克斯", "莱昂纳多·迪卡普里奥", "让·雷诺",
        "罗伯托·贝尼尼", "柊瑠美", "连姆·尼森", "莱昂纳多·迪卡普里奥", "理查·基尔",
        "本·贝尔特", "阿米尔·汗", "热拉尔·朱尼奥", "周星驰", "金·凯瑞",
        "马龙·白兰度", "日高法子", "威尔·史密斯", "费雯·丽", "蒂姆·罗斯"
    };

    /**
     * 生成模拟用户数据
     */
    public void generateUsers(int count) {
        log.info("开始生成 {} 个模拟用户", count);

        for (int i = 1; i <= count; i++) {
            User user = new User();
            user.setId(i);
            user.setUsername("user_" + i);
            user.setPassword("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi");
            user.setEmail("user" + i + "@example.com");
            user.setNickname("测试用户" + i);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());

            try {
                userMapper.insert(user);
            } catch (Exception e) {
                // 忽略重复插入错误
            }
        }

        log.info("模拟用户生成完成");
    }

    /**
     * 生成模拟电影数据
     */
    public void generateMovies(int count) {
        log.info("开始生成 {} 部模拟电影", count);

        Random random = new Random();
        List<Genre> genres = genreMapper.findAll();

        for (int i = 1; i <= count; i++) {
            Movie movie = new Movie();
            movie.setId(i);
            movie.setTitle(MOVIE_TITLES[(i - 1) % MOVIE_TITLES.length] + " " + (1990 + random.nextInt(30)));
            movie.setReleaseDate(LocalDate.of(1990 + random.nextInt(30), 1 + random.nextInt(12), 1 + random.nextInt(28)));
            movie.setRuntime(90 + random.nextInt(60));
            movie.setRating(BigDecimal.valueOf(3.0 + random.nextDouble() * 2.0).setScale(1, BigDecimal.ROUND_HALF_UP));
            movie.setRatingCount(random.nextInt(1000));
            movie.setPosterUrl("https://example.com/poster" + i + ".jpg");
            movie.setOverview("这是一部精彩的电影，讲述了一个动人的故事。");
            movie.setSource("mock");
            movie.setImportedAt(LocalDateTime.now());
            movie.setCreatedAt(LocalDateTime.now());
            movie.setUpdatedAt(LocalDateTime.now());

            try {
                movieMapper.insert(movie);

                // 随机分配类型（1-3个）
                int numGenres = 1 + random.nextInt(3);
                List<Integer> genreIds = new ArrayList<>();
                Set<Integer> selectedIndices = new HashSet<>();
                while (selectedIndices.size() < numGenres) {
                    selectedIndices.add(random.nextInt(Math.min(genres.size(), 18)));
                }
                for (int idx : selectedIndices) {
                    genreIds.add(genres.get(idx).getId());
                }

                if (!genreIds.isEmpty()) {
                    genreMapper.batchInsertMovieGenre(movie.getId(), genreIds);
                }
            } catch (Exception e) {
                // 忽略重复插入错误
            }
        }

        log.info("模拟电影生成完成");
    }

    /**
     * 生成模拟评分数据
     */
    public void generateRatings(int userCount, int movieCount, int ratingsPerUser) {
        log.info("开始生成模拟评分数据");

        Random random = new Random();
        List<Rating> batch = new ArrayList<>();
        final int BATCH_SIZE = 1000;
        int totalRatings = 0;

        for (int userId = 1; userId <= userCount; userId++) {
            // 每个用户随机评分 ratingsPerUser 部电影
            Set<Integer> ratedMovies = new HashSet<>();
            while (ratedMovies.size() < ratingsPerUser) {
                int movieId = 1 + random.nextInt(movieCount);
                if (!ratedMovies.contains(movieId)) {
                    ratedMovies.add(movieId);

                    Rating rating = new Rating();
                    rating.setUserId(userId);
                    rating.setMovieId(movieId);
                    rating.setRating(BigDecimal.valueOf(1 + random.nextDouble() * 4).setScale(1, BigDecimal.ROUND_HALF_UP));
                    rating.setTimestamp(LocalDateTime.now());

                    batch.add(rating);
                    totalRatings++;

                    if (batch.size() >= BATCH_SIZE) {
                        try {
                            ratingMapper.batchInsert(batch);
                            batch.clear();
                            log.info("已生成 {} 条评分", totalRatings);
                        } catch (Exception e) {
                            log.warn("批量插入评分失败: {}", e.getMessage());
                        }
                    }
                }
            }
        }

        // 插入剩余的评分
        if (!batch.isEmpty()) {
            try {
                ratingMapper.batchInsert(batch);
            } catch (Exception e) {
                log.warn("批量插入评分失败: {}", e.getMessage());
            }
        }

        log.info("模拟评分生成完成，共生成 {} 条评分", totalRatings);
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

                if (count % 10 == 0) {
                    log.info("已更新 {} 部电影的评分", count);
                }
            }
        }

        log.info("电影评分更新完成，共更新 {} 部电影", count);
    }

    /**
     * 完整生成流程
     * 生成小规模测试数据
     */
    public void generateAll() {
        log.info("========== 开始生成模拟数据 ==========");

        // 生成 50 个用户
        generateUsers(50);

        // 生成 50 部电影
        generateMovies(50);

        // 生成评分数据（每个用户评分 10-20 部电影）
        generateRatings(50, 50, 15);

        // 更新电影评分
        updateMovieRatings();

        log.info("========== 模拟数据生成完成 ==========");
    }

    /**
     * 生成大规模测试数据（更接近 MovieLens 100K）
     */
    public void generateLargeScale() {
        log.info("========== 开始生成大规模模拟数据 ==========");

        // 生成 943 个用户（与 MovieLens 100K 相同）
        generateUsers(943);

        // 生成 1682 部电影（与 MovieLens 100K 相同）
        generateMovies(1682);

        // 生成 100,000 条评分（与 MovieLens 100K 相同）
        generateRatings(943, 1682, 106);

        // 更新电影评分
        updateMovieRatings();

        log.info("========== 大规模模拟数据生成完成 ==========");
    }
}