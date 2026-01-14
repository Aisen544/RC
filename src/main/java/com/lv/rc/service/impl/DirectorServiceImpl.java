package com.lv.rc.service.impl;

import com.lv.rc.entity.Director;
import com.lv.rc.mapper.DirectorMapper;
import com.lv.rc.service.DirectorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 导演服务实现类
 */
@Service
public class DirectorServiceImpl implements DirectorService {

    @Autowired
    private DirectorMapper directorMapper;

    @Override
    public Director findById(Integer id) {
        return directorMapper.findById(id);
    }

    @Override
    public Director findByName(String name) {
        return directorMapper.findByName(name);
    }

    @Override
    public Director create(Director director) {
        directorMapper.insert(director);
        return director;
    }

    @Override
    public Director update(Director director) {
        directorMapper.update(director);
        return findById(director.getId());
    }

    @Override
    public boolean deleteById(Integer id) {
        return directorMapper.deleteById(id) > 0;
    }

    @Override
    public List<Director> findAll() {
        return directorMapper.findAll();
    }

    @Override
    public List<Director> findByMovieId(Integer movieId) {
        return directorMapper.findByMovieId(movieId);
    }
}