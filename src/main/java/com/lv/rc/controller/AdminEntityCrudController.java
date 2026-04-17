package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.*;
import com.lv.rc.mapper.ActorMapper;
import com.lv.rc.mapper.DirectorMapper;
import com.lv.rc.mapper.FavoriteMapper;
import com.lv.rc.mapper.GenreMapper;
import com.lv.rc.mapper.RatingMapper;
import com.lv.rc.service.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理员实体 CRUD（除 movie/user/comment 外的核心业务表）。
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
public class AdminEntityCrudController {

    @Autowired
    private GenreService genreService;

    @Autowired
    private DirectorService directorService;

    @Autowired
    private ActorService actorService;

    @Autowired
    private RatingService ratingService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private GenreMapper genreMapper;

    @Autowired
    private DirectorMapper directorMapper;

    @Autowired
    private ActorMapper actorMapper;

    @Autowired
    private RatingMapper ratingMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    // ===== genre =====
    @GetMapping("/genres")
    public Result<Map<String, Object>> listGenres(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder,
            @RequestParam(defaultValue = "false") Boolean includeDeleted
    ) {
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 20 : size;
        int offset = (safePage - 1) * safeSize;
        List<Genre> items = genreMapper.findAdminPage(offset, safeSize, keyword, sortBy, sortOrder, includeDeleted);
        int total = genreMapper.countAdminPage(keyword, includeDeleted);
        return Result.success(toPageResult(items, total, safePage, safeSize, keyword, sortBy, sortOrder, includeDeleted));
    }

    @GetMapping("/genres/{id}")
    public Result<Genre> getGenre(@PathVariable Integer id) {
        Genre genre = genreService.findById(id);
        return genre == null ? Result.error("类型不存在") : Result.success(genre);
    }

    @PostMapping("/genres")
    public Result<Genre> createGenre(@RequestBody Genre genre) {
        return Result.success(genreService.create(genre), "创建成功");
    }

    @PutMapping("/genres/{id}")
    public Result<Genre> updateGenre(@PathVariable Integer id, @RequestBody Genre genre) {
        genre.setId(id);
        return Result.success(genreService.update(genre), "更新成功");
    }

    @DeleteMapping("/genres/{id}")
    public Result<Boolean> deleteGenre(@PathVariable Integer id) {
        return Result.success(genreService.deleteById(id), "删除完成");
    }

    // ===== director =====
    @GetMapping("/directors")
    public Result<Map<String, Object>> listDirectors(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder,
            @RequestParam(defaultValue = "false") Boolean includeDeleted
    ) {
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 20 : size;
        int offset = (safePage - 1) * safeSize;
        List<Director> items = directorMapper.findAdminPage(offset, safeSize, keyword, sortBy, sortOrder, includeDeleted);
        int total = directorMapper.countAdminPage(keyword, includeDeleted);
        return Result.success(toPageResult(items, total, safePage, safeSize, keyword, sortBy, sortOrder, includeDeleted));
    }

    @GetMapping("/directors/{id}")
    public Result<Director> getDirector(@PathVariable Integer id) {
        Director director = directorService.findById(id);
        return director == null ? Result.error("导演不存在") : Result.success(director);
    }

    @PostMapping("/directors")
    public Result<Director> createDirector(@RequestBody Director director) {
        return Result.success(directorService.create(director), "创建成功");
    }

    @PutMapping("/directors/{id}")
    public Result<Director> updateDirector(@PathVariable Integer id, @RequestBody Director director) {
        director.setId(id);
        return Result.success(directorService.update(director), "更新成功");
    }

    @DeleteMapping("/directors/{id}")
    public Result<Boolean> deleteDirector(@PathVariable Integer id) {
        return Result.success(directorService.deleteById(id), "删除完成");
    }

    // ===== actor =====
    @GetMapping("/actors")
    public Result<Map<String, Object>> listActors(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "name") String sortBy,
            @RequestParam(defaultValue = "asc") String sortOrder,
            @RequestParam(defaultValue = "false") Boolean includeDeleted
    ) {
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 20 : size;
        int offset = (safePage - 1) * safeSize;
        List<Actor> items = actorMapper.findAdminPage(offset, safeSize, keyword, sortBy, sortOrder, includeDeleted);
        int total = actorMapper.countAdminPage(keyword, includeDeleted);
        return Result.success(toPageResult(items, total, safePage, safeSize, keyword, sortBy, sortOrder, includeDeleted));
    }

    @GetMapping("/actors/{id}")
    public Result<Actor> getActor(@PathVariable Integer id) {
        Actor actor = actorService.findById(id);
        return actor == null ? Result.error("演员不存在") : Result.success(actor);
    }

    @PostMapping("/actors")
    public Result<Actor> createActor(@RequestBody Actor actor) {
        return Result.success(actorService.create(actor), "创建成功");
    }

    @PutMapping("/actors/{id}")
    public Result<Actor> updateActor(@PathVariable Integer id, @RequestBody Actor actor) {
        actor.setId(id);
        return Result.success(actorService.update(actor), "更新成功");
    }

    @DeleteMapping("/actors/{id}")
    public Result<Boolean> deleteActor(@PathVariable Integer id) {
        return Result.success(actorService.deleteById(id), "删除完成");
    }

    // ===== rating =====
    @GetMapping("/ratings")
    public Result<Map<String, Object>> listRatings(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder,
            @RequestParam(defaultValue = "false") Boolean includeDeleted
    ) {
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 20 : size;
        int offset = (safePage - 1) * safeSize;
        List<Rating> items = ratingMapper.findAdminPage(offset, safeSize, keyword, sortBy, sortOrder, includeDeleted);
        int total = ratingMapper.countAdminPage(keyword, includeDeleted);
        return Result.success(toPageResult(items, total, safePage, safeSize, keyword, sortBy, sortOrder, includeDeleted));
    }

    @GetMapping("/ratings/{id}")
    public Result<Rating> getRating(@PathVariable Long id) {
        Rating rating = ratingService.findById(id);
        return rating == null ? Result.error("评分不存在") : Result.success(rating);
    }

    @PostMapping("/ratings")
    public Result<Rating> createRating(@RequestBody Rating rating) {
        return Result.success(ratingService.create(rating), "创建成功");
    }

    @PutMapping("/ratings/{id}")
    public Result<Rating> updateRating(@PathVariable Long id, @RequestBody Rating rating) {
        rating.setId(id);
        return Result.success(ratingService.update(rating), "更新成功");
    }

    @DeleteMapping("/ratings/{id}")
    public Result<Boolean> deleteRating(@PathVariable Long id) {
        return Result.success(ratingService.deleteById(id), "删除完成");
    }

    // ===== favorite =====
    @GetMapping("/favorites")
    public Result<Map<String, Object>> listFavorites(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder,
            @RequestParam(defaultValue = "false") Boolean includeDeleted
    ) {
        int safePage = page == null || page < 1 ? 1 : page;
        int safeSize = size == null || size < 1 ? 20 : size;
        int offset = (safePage - 1) * safeSize;
        List<Favorite> items = favoriteMapper.findAdminPage(offset, safeSize, keyword, sortBy, sortOrder, includeDeleted);
        int total = favoriteMapper.countAdminPage(keyword, includeDeleted);
        return Result.success(toPageResult(items, total, safePage, safeSize, keyword, sortBy, sortOrder, includeDeleted));
    }

    @GetMapping("/favorites/{id}")
    public Result<Favorite> getFavorite(@PathVariable Integer id) {
        Favorite favorite = favoriteService.findById(id);
        return favorite == null ? Result.error("收藏不存在") : Result.success(favorite);
    }

    @PostMapping("/favorites")
    public Result<Favorite> createFavorite(@RequestBody Favorite favorite) {
        if (favorite.getUserId() == null || favorite.getMovieId() == null) {
            return Result.error("userId 和 movieId 不能为空");
        }
        return Result.success(favoriteService.add(favorite.getUserId(), favorite.getMovieId()), "创建成功");
    }

    @PutMapping("/favorites/{id}")
    public Result<Favorite> updateFavorite(@PathVariable Integer id, @RequestBody Favorite favorite) {
        favorite.setId(id);
        return Result.success(favoriteService.update(favorite), "更新成功");
    }

    @DeleteMapping("/favorites/{id}")
    public Result<Boolean> deleteFavorite(@PathVariable Integer id) {
        return Result.success(favoriteService.deleteById(id), "删除完成");
    }

    private static <T> Map<String, Object> toPageResult(
            List<T> items,
            int total,
            int page,
            int size,
            String keyword,
            String sortBy,
            String sortOrder,
            Boolean includeDeleted
    ) {
        Map<String, Object> data = new HashMap<>();
        data.put("items", items);
        data.put("total", total);
        data.put("page", page);
        data.put("size", size);
        data.put("keyword", keyword);
        data.put("sortBy", sortBy);
        data.put("sortOrder", sortOrder);
        data.put("includeDeleted", includeDeleted);
        return data;
    }
}

