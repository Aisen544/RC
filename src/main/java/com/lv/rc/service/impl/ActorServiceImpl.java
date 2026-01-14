package com.lv.rc.service.impl;

import com.lv.rc.entity.Actor;
import com.lv.rc.mapper.ActorMapper;
import com.lv.rc.service.ActorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 演员服务实现类
 */
@Service
public class ActorServiceImpl implements ActorService {

    @Autowired
    private ActorMapper actorMapper;

    @Override
    public Actor findById(Integer id) {
        return actorMapper.findById(id);
    }

    @Override
    public Actor findByName(String name) {
        return actorMapper.findByName(name);
    }

    @Override
    public Actor create(Actor actor) {
        actorMapper.insert(actor);
        return actor;
    }

    @Override
    public Actor update(Actor actor) {
        actorMapper.update(actor);
        return findById(actor.getId());
    }

    @Override
    public boolean deleteById(Integer id) {
        return actorMapper.deleteById(id) > 0;
    }

    @Override
    public List<Actor> findAll() {
        return actorMapper.findAll();
    }

    @Override
    public List<Actor> findByMovieId(Integer movieId) {
        return actorMapper.findByMovieId(movieId);
    }
}