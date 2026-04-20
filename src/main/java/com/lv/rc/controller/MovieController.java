package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.Genre;
import com.lv.rc.entity.Movie;
import com.lv.rc.service.GenreService;
import com.lv.rc.service.MovieService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 电影控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/movies")
public class MovieController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private GenreService genreService;

    /**
     * 获取电影列表
     * GET /api/movies
     */
    @GetMapping
    public Result<List<Movie>> getAllMovies(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        try {
            List<Movie> movies;
            if (page != null && size != null) {
                // 分页查询
                int offset = (page - 1) * size;
                movies = movieService.findByPage(offset, size);
            } else {
                // 查询所有
                movies = movieService.findAll();
            }
            return Result.success(movies);
        } catch (Exception e) {
            log.error("获取电影列表失败", e);
            return Result.error("获取电影列表失败");
        }
    }

    /**
     * 获取电影详情
     * GET /api/movies/{id}
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getMovieDetail(@PathVariable Integer id) {
        try {
            Movie movie = movieService.findById(id);
            if (movie == null) {
                return Result.error("电影不存在");
            }

            List<Genre> genres = genreService.findByMovieId(id);

            Map<String, Object> data = new HashMap<>();
            data.put("movie", movie);
            data.put("genres", genres);

            return Result.success(data);
        } catch (Exception e) {
            log.error("获取电影详情失败", e);
            return Result.error("获取电影详情失败");
        }
    }

    /**
     * 搜索电影
     * GET /api/movies/search?keyword=xxx
     */
    @GetMapping("/search")
    public Result<List<Movie>> searchMovies(@RequestParam String keyword) {
        try {
            List<Movie> movies = movieService.search(keyword);
            return Result.success(movies);
        } catch (Exception e) {
            log.error("搜索电影失败", e);
            return Result.error("搜索失败");
        }
    }

    /**
     * 获取热门电影
     * GET /api/movies/popular?limit=10 或 /api/movies/popular?page=1&size=20
     */
    @GetMapping("/popular")
    public Result<List<Movie>> getPopularMovies(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer limit) {
        try {
            List<Movie> movies;
            if (page != null && size != null) {
                int pageNum = Math.max(page, 1);
                int pageSize = Math.max(size, 1);
                int offset = (pageNum - 1) * pageSize;
                movies = movieService.findPopularMoviesPage(offset, pageSize);
            } else {
                int actualLimit = (limit != null && limit > 0) ? limit : 10;
                movies = movieService.findPopularMovies(actualLimit);
            }
            return Result.success(movies);
        } catch (Exception e) {
            log.error("获取热门电影失败", e);
            return Result.error("获取热门电影失败");
        }
    }

    /**
     * 获取热门电影总数
     * GET /api/movies/popular/count
     */
    @GetMapping("/popular/count")
    public Result<Integer> getPopularMoviesCount() {
        try {
            int total = movieService.countPopularMovies();
            return Result.success(total);
        } catch (Exception e) {
            log.error("获取热门电影总数失败", e);
            return Result.error("获取热门电影总数失败");
        }
    }

    /**
     * 获取最新电影
     * GET /api/movies/latest?limit=10 或 /api/movies/latest?page=1&size=20
     */
    @GetMapping("/latest")
    public Result<List<Movie>> getLatestMovies(
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer limit) {
        try {
            List<Movie> movies;
            if (page != null && size != null) {
                int pageNum = Math.max(page, 1);
                int pageSize = Math.max(size, 1);
                int offset = (pageNum - 1) * pageSize;
                movies = movieService.findLatestMoviesPage(offset, pageSize);
            } else {
                int actualLimit = (limit != null && limit > 0) ? limit : 10;
                movies = movieService.findLatestMovies(actualLimit);
            }
            return Result.success(movies);
        } catch (Exception e) {
            log.error("获取最新电影失败", e);
            return Result.error("获取最新电影失败");
        }
    }

    /**
     * 获取最新电影总数
     * GET /api/movies/latest/count
     */
    @GetMapping("/latest/count")
    public Result<Integer> getLatestMoviesCount() {
        try {
            int total = movieService.countLatestMovies();
            return Result.success(total);
        } catch (Exception e) {
            log.error("获取最新电影总数失败", e);
            return Result.error("获取最新电影总数失败");
        }
    }

    /**
     * 获取新上映电影（爬虫数据）
     * GET /api/movies/new?days=7
     */
    @GetMapping("/new")
    public Result<List<Movie>> getNewMovies(
            @RequestParam(defaultValue = "7") Integer days) {
        try {
            List<Movie> movies = movieService.findMoviesCrawledSince(
                java.time.LocalDateTime.now().minusDays(days));
            return Result.success(movies);
        } catch (Exception e) {
            log.error("获取新上映电影失败", e);
            return Result.error("获取新上映电影失败");
        }
    }

    /**
     * 获取电影统计信息
     * GET /api/movies/stats
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getMovieStats() {
        try {
            int totalCount = movieService.count();
            List<Movie> popularMovies = movieService.findPopularMovies(5);

            Map<String, Object> data = new HashMap<>();
            data.put("totalCount", totalCount);
            data.put("topRated", popularMovies);

            return Result.success(data);
        } catch (Exception e) {
            log.error("获取电影统计失败", e);
            return Result.error("获取电影统计失败");
        }
    }

    /**
     * 创建电影（管理员）
     * POST /api/movies
     */
    @PostMapping
    public Result<Movie> createMovie(@RequestBody Movie movie) {
        try {
            Movie created = movieService.create(movie);
            return Result.success(created, "创建成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("创建电影失败", e);
            return Result.error("创建失败");
        }
    }

    /**
     * 更新电影（管理员）
     * PUT /api/movies/{id}
     */
    @PutMapping("/{id}")
    public Result<Movie> updateMovie(@PathVariable Integer id, @RequestBody Movie movie) {
        try {
            movie.setId(id);
            Movie updated = movieService.update(movie);
            return Result.success(updated, "更新成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("更新电影失败", e);
            return Result.error("更新失败");
        }
    }

    /**
     * 删除电影（管理员）
     * DELETE /api/movies/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteMovie(@PathVariable Integer id) {
        try {
            boolean deleted = movieService.deleteById(id);
            if (deleted) {
                return Result.success(null, "删除成功");
            } else {
                return Result.error("删除失败");
            }
        } catch (Exception e) {
            log.error("删除电影失败", e);
            return Result.error("删除失败");
        }
    }
}