package com.lv.rc.service.impl;

import com.lv.rc.entity.Rating;
import com.lv.rc.mapper.MovieMapper;
import com.lv.rc.mapper.RatingMapper;
import com.lv.rc.service.MovieService;
import com.lv.rc.service.RatingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

/**
 * 评分服务实现类
 */
@Slf4j
@Service
public class RatingServiceImpl implements RatingService {

    @Autowired
    private RatingMapper ratingMapper;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private MovieService movieService;

    @Override
    public Rating findById(Long id) {
        return ratingMapper.findById(id);
    }

    @Override
    public Rating findByUserAndMovie(Integer userId, Integer movieId) {
        return ratingMapper.findByUserAndMovie(userId, movieId);
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "similarityMatrix", cacheManager = "similarityMatrixCacheManager", allEntries = true)
    public Rating create(Rating rating) {
        ratingMapper.insert(rating);

        // 更新电影评分
        updateMovieRating(rating.getMovieId());

        return rating;
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "similarityMatrix", cacheManager = "similarityMatrixCacheManager", allEntries = true)
    public Rating update(Rating rating) {
        ratingMapper.update(rating);

        // 更新电影评分
        updateMovieRating(rating.getMovieId());

        return findById(rating.getId());
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "similarityMatrix", cacheManager = "similarityMatrixCacheManager", allEntries = true)
    public boolean deleteById(Long id) {
        Rating rating = findById(id);
        if (rating != null) {
            boolean deleted = ratingMapper.deleteById(id) > 0;
            if (deleted) {
                // 更新电影评分
                updateMovieRating(rating.getMovieId());
            }
            return deleted;
        }
        return false;
    }

    @Override
    public List<Rating> findByUserId(Integer userId) {
        return ratingMapper.findByUserId(userId);
    }

    @Override
    public List<Rating> findByMovieId(Integer movieId) {
        return ratingMapper.findByMovieId(movieId);
    }

    @Override
    public List<Rating> findAll() {
        return ratingMapper.findAll();
    }

    @Override
    public List<Integer> getAllUserIds() {
        return ratingMapper.getAllUserIds();
    }

    @Override
    public List<Rating> getTopRatingsByUser(Integer userId, int limit) {
        return ratingMapper.getTopRatingsByUser(userId, limit);
    }

    @Override
    public int countByUserId(Integer userId) {
        return ratingMapper.countByUserId(userId);
    }

    @Override
    public int countByMovieId(Integer movieId) {
        return ratingMapper.countByMovieId(movieId);
    }

    @Override
    public Double getAverageRating(Integer movieId) {
        return ratingMapper.getAverageRating(movieId);
    }

    @Override
    @Transactional
    public Rating rateMovie(Integer userId, Integer movieId, Double rating) {
        // 验证评分范围
        if (rating < 0.5 || rating > 5.0) {
            throw new IllegalArgumentException("评分必须在 0.5 到 5.0 之间");
        }

        // 检查是否已评分
        Rating existing = findByUserAndMovie(userId, movieId);
        if (existing != null) {
            // 更新评分
            existing.setRating(BigDecimal.valueOf(rating));
            return update(existing);
        } else {
            // 创建新评分
            Rating newRating = new Rating();
            newRating.setUserId(userId);
            newRating.setMovieId(movieId);
            newRating.setRating(BigDecimal.valueOf(rating));
            return create(newRating);
        }
    }

    @Override
    @Transactional
    public boolean deleteByUserAndMovie(Integer userId, Integer movieId) {
        Rating rating = findByUserAndMovie(userId, movieId);
        if (rating != null) {
            return deleteById(rating.getId());
        }
        return false;
    }

    @Override
    public RatingStats getUserRatingStats(Integer userId) {
        List<Rating> ratings = findByUserId(userId);

        if (ratings.isEmpty()) {
            return new RatingStats(userId, 0, null, null, null);
        }

        int count = ratings.size();
        double sum = ratings.stream()
                .mapToDouble(r -> r.getRating().doubleValue())
                .sum();
        double average = sum / count;

        int max = ratings.stream()
                .mapToInt(r -> r.getRating().intValue())
                .max()
                .orElse(0);

        int min = ratings.stream()
                .mapToInt(r -> r.getRating().intValue())
                .min()
                .orElse(0);

        return new RatingStats(userId, count, average, max, min);
    }

    /**
     * 更新电影评分
     */
    private void updateMovieRating(Integer movieId) {
        Double avgRating = ratingMapper.getAverageRating(movieId);
        Integer ratingCount = ratingMapper.countByMovieId(movieId);

        if (avgRating != null && ratingCount > 0) {
            movieMapper.updateRating(movieId, avgRating, ratingCount);
        }
    }
}