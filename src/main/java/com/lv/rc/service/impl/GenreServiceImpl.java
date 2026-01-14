package com.lv.rc.service.impl;

import com.lv.rc.entity.Genre;
import com.lv.rc.mapper.GenreMapper;
import com.lv.rc.service.GenreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 电影类型服务实现类
 */
@Service
public class GenreServiceImpl implements GenreService {

    @Autowired
    private GenreMapper genreMapper;

    @Override
    public Genre findById(Integer id) {
        return genreMapper.findById(id);
    }

    @Override
    public Genre findByName(String name) {
        return genreMapper.findByName(name);
    }

    @Override
    public Genre create(Genre genre) {
        genreMapper.insert(genre);
        return genre;
    }

    @Override
    public Genre update(Genre genre) {
        genreMapper.update(genre);
        return findById(genre.getId());
    }

    @Override
    public boolean deleteById(Integer id) {
        return genreMapper.deleteById(id) > 0;
    }

    @Override
    public List<Genre> findAll() {
        return genreMapper.findAll();
    }

    @Override
    public List<Genre> findByMovieId(Integer movieId) {
        return genreMapper.findByMovieId(movieId);
    }
}