package com.lv.rc.service.impl;

import com.lv.rc.entity.Actor;
import com.lv.rc.entity.Director;
import com.lv.rc.entity.Genre;
import com.lv.rc.entity.Movie;
import com.lv.rc.mapper.ActorMapper;
import com.lv.rc.mapper.DirectorMapper;
import com.lv.rc.mapper.GenreMapper;
import com.lv.rc.mapper.MovieMapper;
import com.lv.rc.service.MovieService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 电影服务实现类（优化版）
 */
@Slf4j
@Service
public class MovieServiceImpl implements MovieService {

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private GenreMapper genreMapper;

    @Autowired
    private DirectorMapper directorMapper;

    @Autowired
    private ActorMapper actorMapper;

    @Override
    public Movie findById(Integer id) {
        Movie movie = movieMapper.findById(id);
        if (movie != null) {
            fillRelatedData(movie);
        }
        return movie;
    }

    @Override
    public List<Movie> findByIds(List<Integer> movieIds) {
        if (movieIds == null || movieIds.isEmpty()) {
            return Collections.emptyList();
        }

        List<Movie> movies = movieMapper.findByIds(movieIds);
        if (movies.isEmpty()) {
            return movies;
        }

        List<Integer> actualMovieIds = movies.stream()
                .map(Movie::getId)
                .collect(Collectors.toList());

        // 批量查询并填充关联数据
        fillRelatedDataForMovies(movies, actualMovieIds);

        return movies;
    }

    @Override
    public List<Movie> findByTitle(String title) {
        return movieMapper.findByTitleLike(title);
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "similarityMatrix", cacheManager = "similarityMatrixCacheManager", allEntries = true)
    public Movie create(Movie movie) {
        validateMovieCreate(movie);
        movieMapper.insert(movie);
        return movieMapper.findById(movie.getId());
    }

    @Override
    @Transactional
    public Movie update(Movie movie) {
        validateMovieUpdate(movie);
        movieMapper.update(movie);
        return findById(movie.getId());
    }

    @Override
    @Transactional
    @CacheEvict(cacheNames = "similarityMatrix", cacheManager = "similarityMatrixCacheManager", allEntries = true)
    public boolean deleteById(Integer id) {
        return movieMapper.deleteById(id) > 0;
    }

    /**
     * 优化后的 findAll 方法 - 使用批量查询解决 N+1 问题
     * 将原来的 1 + N×3 次查询优化为 4 次查询
     */
    @Override
    public List<Movie> findAll() {
        List<Movie> movies = movieMapper.findAll();
        
        if (movies.isEmpty()) {
            return movies;
        }
        
        // 批量查询所有电影的ID
        List<Integer> movieIds = movies.stream()
                .map(Movie::getId)
                .collect(Collectors.toList());
        
        // 批量查询所有电影的导演（1次查询）
        Map<Integer, List<String>> directorMap = directorMapper.findByMovieIds(movieIds)
                .stream()
                .collect(Collectors.groupingBy(
                        Director::getMovieId,
                        Collectors.mapping(Director::getName, Collectors.toList())
                ));
        
        // 批量查询所有电影的演员（1次查询）
        Map<Integer, List<String>> actorMap = actorMapper.findByMovieIds(movieIds)
                .stream()
                .collect(Collectors.groupingBy(
                        Actor::getMovieId,
                        Collectors.mapping(Actor::getName, Collectors.toList())
                ));
        
        // 批量查询所有电影的类型（1次查询）
        Map<Integer, List<String>> genreMap = genreMapper.findByMovieIds(movieIds)
                .stream()
                .collect(Collectors.groupingBy(
                        Genre::getMovieId,
                        Collectors.mapping(Genre::getName, Collectors.toList())
                ));
        
        // 填充关联数据
        for (Movie movie : movies) {
            movie.setDirectors(directorMap.getOrDefault(movie.getId(), Collections.emptyList()));
            movie.setActors(actorMap.getOrDefault(movie.getId(), Collections.emptyList()));
            movie.setGenres(genreMap.getOrDefault(movie.getId(), Collections.emptyList()));
        }
        
        log.info("批量查询完成，查询了 {} 部电影的关联数据", movies.size());
        return movies;
    }

    @Override
    public List<Integer> getAllMovieIds() {
        return movieMapper.getAllMovieIds();
    }

    @Override
    public List<Movie> findByPage(int offset, int limit) {
        return movieMapper.findByPage(offset, limit);
    }

    @Override
    public int count() {
        return movieMapper.count();
    }

    @Override
    public int countMoviesWithDirectors() {
        return movieMapper.countMoviesWithDirectors();
    }

    @Override
    public int countMoviesWithActors() {
        return movieMapper.countMoviesWithActors();
    }

    @Override
    public int countMoviesWithGenres() {
        return movieMapper.countMoviesWithGenres();
    }

    @Override
    public List<Movie> findBySource(String source) {
        return movieMapper.findBySource(source);
    }

    @Override
    public List<Movie> findMoviesCrawledSince(LocalDateTime since) {
        return movieMapper.findMoviesCrawledSince(since);
    }

    @Override
    public int countNewMoviesSince(LocalDateTime since) {
        return movieMapper.countNewMoviesSince(since);
    }

    @Override
    public int countNewMoviesBetween(LocalDateTime start, LocalDateTime end) {
        return movieMapper.countNewMoviesBetween(start, end);
    }

    @Override
    public List<Movie> findPopularNewMovies(int limit) {
        return movieMapper.findPopularNewMovies(limit);
    }

    /**
     * 优化后的热门电影查询 - 使用 SQL 直接排序
     */
    @Override
    @Cacheable(value = "popularMovies", key = "#limit", unless = "#result == null || #result.isEmpty()")
    public List<Movie> findPopularMovies(int limit) {
        return movieMapper.findPopularMovies(limit);
    }

    @Override
    public List<Movie> findPopularMoviesPage(int offset, int limit) {
        return movieMapper.findPopularMoviesPage(offset, limit);
    }

    @Override
    public int countPopularMovies() {
        return movieMapper.countPopularMovies();
    }

    /**
     * 优化后的最新电影查询 - 使用 SQL 直接排序
     */
    @Override
    @Cacheable(value = "latestMovies", key = "#limit", unless = "#result == null || #result.isEmpty()")
    public List<Movie> findLatestMovies(int limit) {
        return movieMapper.findLatestMovies(limit);
    }

    @Override
    public List<Movie> findLatestMoviesPage(int offset, int limit) {
        return movieMapper.findLatestMoviesPage(offset, limit);
    }

    @Override
    public int countLatestMovies() {
        return movieMapper.countLatestMovies();
    }

    @Override
    public List<Genre> findGenresByMovieId(Integer movieId) {
        return genreMapper.findByMovieId(movieId);
    }

    @Override
    @Transactional
    public void updateRating(Integer movieId, Double rating, Integer count) {
        movieMapper.updateRating(movieId, rating, count);
    }

    @Override
    public List<Movie> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        return findByTitle(keyword.trim());
    }

    @Override
    public Movie getMovieDetail(Integer id) {
        return findById(id);
    }

    /**
     * 为单个电影填充关联数据
     * 用于 findById 方法
     */
    private void fillRelatedData(Movie movie) {
        if (movie == null) return;

        // 查询导演
        List<Director> directors = directorMapper.findByMovieId(movie.getId());
        if (directors != null && !directors.isEmpty()) {
            movie.setDirectors(directors.stream()
                    .map(Director::getName)
                    .collect(Collectors.toList()));
        }

        // 查询演员
        List<Actor> actors = actorMapper.findByMovieId(movie.getId());
        if (actors != null && !actors.isEmpty()) {
            movie.setActors(actors.stream()
                    .map(Actor::getName)
                    .collect(Collectors.toList()));
        }

        // 查询类型
        List<Genre> genres = genreMapper.findByMovieId(movie.getId());
        if (genres != null && !genres.isEmpty()) {
            movie.setGenres(genres.stream()
                    .map(Genre::getName)
                    .collect(Collectors.toList()));
        }
    }

    /**
     * 批量填充关联数据
     * 用于 findByIds 方法
     */
    private void fillRelatedDataForMovies(List<Movie> movies, List<Integer> movieIds) {
        if (movies == null || movies.isEmpty() || movieIds == null || movieIds.isEmpty()) {
            return;
        }

        // 批量查询所有电影的导演
        Map<Integer, List<String>> directorMap = directorMapper.findByMovieIds(movieIds)
                .stream()
                .collect(Collectors.groupingBy(
                        Director::getMovieId,
                        Collectors.mapping(Director::getName, Collectors.toList())
                ));

        // 批量查询所有电影的演员
        Map<Integer, List<String>> actorMap = actorMapper.findByMovieIds(movieIds)
                .stream()
                .collect(Collectors.groupingBy(
                        Actor::getMovieId,
                        Collectors.mapping(Actor::getName, Collectors.toList())
                ));

        // 批量查询所有电影的类型
        Map<Integer, List<String>> genreMap = genreMapper.findByMovieIds(movieIds)
                .stream()
                .collect(Collectors.groupingBy(
                        Genre::getMovieId,
                        Collectors.mapping(Genre::getName, Collectors.toList())
                ));

        // 填充关联数据
        for (Movie movie : movies) {
            movie.setDirectors(directorMap.getOrDefault(movie.getId(), Collections.emptyList()));
            movie.setActors(actorMap.getOrDefault(movie.getId(), Collections.emptyList()));
            movie.setGenres(genreMap.getOrDefault(movie.getId(), Collections.emptyList()));
        }
    }

    private void validateMovieCreate(Movie m) {
        if (m == null) {
            throw new IllegalArgumentException("请求体不能为空");
        }
        if (m.getTitle() == null || m.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        validateMovieNumbers(m);
    }

    private void validateMovieUpdate(Movie m) {
        if (m == null || m.getId() == null) {
            throw new IllegalArgumentException("电影ID不能为空");
        }
        if (m.getTitle() != null && m.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("标题不能为空");
        }
        validateMovieNumbers(m);
    }

    private void validateMovieNumbers(Movie m) {
        if (m.getRuntime() != null && m.getRuntime() < 0) {
            throw new IllegalArgumentException("时长不能为负数");
        }
        if (m.getRatingCount() != null && m.getRatingCount() < 0) {
            throw new IllegalArgumentException("评分人数不能为负数");
        }
        if (m.getRating() != null) {
            if (m.getRating().compareTo(BigDecimal.ZERO) < 0
                    || m.getRating().compareTo(new BigDecimal("10")) > 0) {
                throw new IllegalArgumentException("平均评分需在 0～10 之间");
            }
        }
    }
}