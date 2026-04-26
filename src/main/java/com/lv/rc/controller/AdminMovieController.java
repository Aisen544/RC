package com.lv.rc.controller;

import com.lv.rc.dto.Result;
import com.lv.rc.entity.Movie;
import com.lv.rc.mapper.MovieMapper;
import com.lv.rc.security.jwt.JwtAuthUtils;
import com.lv.rc.service.AdminAuditLogService;
import com.lv.rc.service.MovieExcelImportService;
import com.lv.rc.service.MovieService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端影片列表与 CRUD（统一走 /api/admin/movies，使用管理员 JWT）。
 */
@Slf4j
@RestController
@RequestMapping("/api/admin")
public class AdminMovieController {

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private MovieService movieService;

    @Autowired
    private MovieExcelImportService movieExcelImportService;

    @Autowired
    private AdminAuditLogService adminAuditLogService;

    @GetMapping("/movies")
    public Result<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String releaseDateStart,
            @RequestParam(required = false) String releaseDateEnd,
            @RequestParam(required = false) Double ratingMin,
            @RequestParam(required = false) Double ratingMax,
            @RequestParam(required = false) Integer runtimeMin,
            @RequestParam(required = false) Integer runtimeMax,
            @RequestParam(required = false) String hasPoster,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder
    ) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }

            int safePage = page == null || page < 1 ? 1 : page;
            int safeSize = size == null || size < 1 ? 20 : size;
            int offset = (safePage - 1) * safeSize;
            LocalDate safeReleaseDateStart = parseDateOrNull(releaseDateStart);
            LocalDate safeReleaseDateEnd = parseDateOrNull(releaseDateEnd);
            Boolean safeHasPoster = parseBoolOrNull(hasPoster);

            List<Movie> items = movieMapper.findAdminPage(
                    offset,
                    safeSize,
                    keyword,
                    source,
                    safeReleaseDateStart,
                    safeReleaseDateEnd,
                    ratingMin,
                    ratingMax,
                    runtimeMin,
                    runtimeMax,
                    safeHasPoster,
                    sortBy,
                    sortOrder
            );
            int total = movieMapper.countAdminPage(
                    keyword,
                    source,
                    safeReleaseDateStart,
                    safeReleaseDateEnd,
                    ratingMin,
                    ratingMax,
                    runtimeMin,
                    runtimeMax,
                    safeHasPoster
            );

            Map<String, Object> data = new HashMap<>();
            data.put("items", items);
            data.put("total", total);
            data.put("page", safePage);
            data.put("size", safeSize);
            data.put("keyword", keyword);
            data.put("source", source);
            data.put("releaseDateStart", safeReleaseDateStart);
            data.put("releaseDateEnd", safeReleaseDateEnd);
            data.put("ratingMin", ratingMin);
            data.put("ratingMax", ratingMax);
            data.put("runtimeMin", runtimeMin);
            data.put("runtimeMax", runtimeMax);
            data.put("hasPoster", safeHasPoster);
            data.put("sortBy", sortBy);
            data.put("sortOrder", sortOrder);
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取影片列表失败", e);
            return Result.error("获取影片列表失败");
        }
    }

    @PostMapping("/movies")
    public Result<Movie> create(@RequestBody Movie movie) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }
            Movie created = movieService.create(movie);
            return Result.success(created, "创建成功");
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            log.error("创建电影失败", e);
            return Result.error("创建失败");
        }
    }

    @PutMapping("/movies/{id}")
    public Result<Movie> update(@PathVariable Integer id, @RequestBody Movie movie) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }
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

    @DeleteMapping("/movies/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }
            boolean deleted = movieService.deleteById(id);
            if (deleted) {
                return Result.success(null, "删除成功");
            }
            return Result.error("删除失败");
        } catch (Exception e) {
            log.error("删除电影失败", e);
            return Result.error("删除失败");
        }
    }

    @GetMapping("/movies/import-template")
    public ResponseEntity<byte[]> downloadImportTemplate() {
        Integer adminUserId = JwtAuthUtils.getCurrentUserId();
        if (adminUserId == null) {
            return ResponseEntity.status(401).build();
        }
        byte[] body = movieExcelImportService.buildTemplate();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=movie-import-template.xlsx")
                .body(body);
    }

    @PostMapping("/movies/import-excel")
    public Result<MovieExcelImportService.ImportResult> importMoviesExcel(
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request
    ) {
        try {
            Integer adminUserId = JwtAuthUtils.getCurrentUserId();
            if (adminUserId == null) {
                return Result.error("未登录");
            }
            if (file == null || file.isEmpty()) {
                return Result.error("请上传 Excel 文件");
            }
            String fileName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
            if (!fileName.endsWith(".xlsx")) {
                return Result.error("仅支持 .xlsx 格式");
            }

            MovieExcelImportService.ImportResult data = movieExcelImportService.importExcel(file.getInputStream());

            Map<String, Object> meta = new HashMap<>();
            meta.put("fileName", file.getOriginalFilename());
            meta.put("totalRows", data.getTotalRows());
            meta.put("insertedCount", data.getInsertedCount());
            meta.put("updatedCount", data.getUpdatedCount());
            meta.put("failedCount", data.getFailedCount());
            meta.put("neo4jSyncStatus", data.getNeo4jSyncStatus());
            adminAuditLogService.log(
                    adminUserId,
                    "IMPORT_MOVIE_EXCEL",
                    "MOVIE",
                    null,
                    meta,
                    request.getRemoteAddr()
            );
            return Result.success(data, "导入完成");
        } catch (Exception e) {
            log.error("Excel 导入电影失败", e);
            return Result.error("导入失败: " + e.getMessage());
        }
    }

    private static LocalDate parseDateOrNull(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDate.parse(value.trim());
        } catch (Exception ignore) {
            return null;
        }
    }

    private static Boolean parseBoolOrNull(String value) {
        if (value == null || value.isBlank()) return null;
        String v = value.trim().toLowerCase();
        if ("true".equals(v) || "1".equals(v)) return true;
        if ("false".equals(v) || "0".equals(v)) return false;
        return null;
    }
}
