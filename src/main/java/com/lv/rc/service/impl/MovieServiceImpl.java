package com.lv.rc.service.impl;

import com.lv.rc.entity.Genre;
import com.lv.rc.entity.Movie;
import com.lv.rc.mapper.GenreMapper;
import com.lv.rc.mapper.MovieMapper;
import com.lv.rc.service.MovieService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 电影服务实现类
 */
@Slf4j
@Service
public class MovieServiceImpl implements MovieService {

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private GenreMapper genreMapper;

    @Override
    public Movie findById(Integer id) {
        return movieMapper.findById(id);
    }

    @Override
    public List<Movie> findByTitle(String title) {
        return movieMapper.findByTitleLike(title);
    }

    @Override
    @Transactional
    public Movie create(Movie movie) {
        movieMapper.insert(movie);
        return movie;
    }

    @Override
    @Transactional
    public Movie update(Movie movie) {
        movieMapper.update(movie);
        return findById(movie.getId());
    }

    @Override
    @Transactional
    public boolean deleteById(Integer id) {
        return movieMapper.deleteById(id) > 0;
    }

    @Override
    public List<Movie> findAll() {
        return movieMapper.findAll();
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
    public List<Movie> findBySource(String source) {
        return movieMapper.findBySource(source);
    }

    @Override
    public List<Movie> findMoviesCrawledSince(LocalDateTime since) {
        return movieMapper.findMoviesCrawledSince(since);
    }

    @Override
    public List<Movie> findPopularNewMovies(int limit) {
        return movieMapper.findPopularNewMovies(limit);
    }

    @Override
    public List<Movie> findPopularMovies(int limit) {
        List<Movie> movies = movieMapper.findAll();
        return movies.stream()
                .filter(m -> m.getRatingCount() != null && m.getRatingCount() > 0)
                .sorted((m1, m2) -> m2.getRating().compareTo(m1.getRating()))
                .limit(limit)
                .toList();
    }

    @Override
    public List<Movie> findLatestMovies(int limit) {
        List<Movie> movies = movieMapper.findAll();
        return movies.stream()
                .filter(m -> m.getReleaseDate() != null)
                .sorted((m1, m2) -> m2.getReleaseDate().compareTo(m1.getReleaseDate()))
                .limit(limit)
                .toList();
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
        Movie movie = findById(id);
        if (movie != null) {
            List<Genre> genres = findGenresByMovieId(id);
            // 注意：这里需要扩展 Movie 实体类来包含 genres 字段
            // 或者使用 DTO 来返回完整信息
        }
        return movie;
    }
}