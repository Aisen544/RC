package com.lv.rc.service.impl;

import com.lv.rc.entity.Favorite;
import com.lv.rc.entity.Movie;
import com.lv.rc.mapper.FavoriteMapper;
import com.lv.rc.service.FavoriteService;
import com.lv.rc.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private MovieService movieService;

    @Override
    @Transactional
    public Favorite add(Integer userId, Integer movieId) {
        Favorite active = favoriteMapper.findByUserAndMovie(userId, movieId);
        if (active != null) {
            return active;
        }

        Favorite existing = favoriteMapper.findByUserAndMovieIncludeDeleted(userId, movieId);
        if (existing != null) {
            favoriteMapper.restoreByUserAndMovie(userId, movieId);
            return favoriteMapper.findByUserAndMovie(userId, movieId);
        }

        Favorite f = new Favorite();
        f.setUserId(userId);
        f.setMovieId(movieId);
        favoriteMapper.insert(f);
        return favoriteMapper.findById(f.getId());
    }

    @Override
    @Transactional
    public boolean remove(Integer userId, Integer movieId) {
        return favoriteMapper.deleteByUserAndMovie(userId, movieId) > 0;
    }

    @Override
    public boolean isFavorited(Integer userId, Integer movieId) {
        if (userId == null) return false;
        return favoriteMapper.findByUserAndMovie(userId, movieId) != null;
    }

    @Override
    public Favorite findById(Integer id) {
        return favoriteMapper.findById(id);
    }

    @Override
    public List<Favorite> findAll() {
        return favoriteMapper.findAll();
    }

    @Override
    @Transactional
    public Favorite update(Favorite favorite) {
        favoriteMapper.update(favorite);
        return favoriteMapper.findById(favorite.getId());
    }

    @Override
    @Transactional
    public boolean deleteById(Integer id) {
        return favoriteMapper.deleteById(id) > 0;
    }

    @Override
    public List<Integer> findMovieIdsByUserId(Integer userId) {
        List<Integer> ids = favoriteMapper.findMovieIdsByUserId(userId);
        return ids != null ? ids : Collections.emptyList();
    }

    @Override
    public List<Movie> findMoviesByUserId(Integer userId) {
        List<Integer> ids = findMovieIdsByUserId(userId);
        if (ids.isEmpty()) return Collections.emptyList();
        List<Movie> movies = movieService.findByIds(ids);
        return ids.stream()
                .map(id -> movies.stream().filter(m -> m.getId().equals(id)).findFirst().orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }
}
