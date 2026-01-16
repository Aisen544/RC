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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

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
        List<Movie> movies = movieMapper.findAll();
        for (Movie movie : movies) {
            fillRelatedData(movie);
        }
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
                .collect(Collectors.toList());
    }

    @Override
    public List<Movie> findLatestMovies(int limit) {
        List<Movie> movies = movieMapper.findAll();
        return movies.stream()
                .filter(m -> m.getReleaseDate() != null)
                .sorted((m1, m2) -> m2.getReleaseDate().compareTo(m1.getReleaseDate()))
                .limit(limit)
                .collect(Collectors.toList());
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
     * 为电影填充关联数据（导演、演员、类型）
     * 从数据库中查询真实的关联数据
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
}