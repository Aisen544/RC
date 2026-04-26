package com.lv.rc.service.impl;

import com.lv.rc.entity.Actor;
import com.lv.rc.entity.Director;
import com.lv.rc.entity.Genre;
import com.lv.rc.entity.Movie;
import com.lv.rc.mapper.ActorMapper;
import com.lv.rc.mapper.DirectorMapper;
import com.lv.rc.mapper.GenreMapper;
import com.lv.rc.mapper.MovieMapper;
import com.lv.rc.service.MovieExcelImportService;
import com.lv.rc.util.Neo4jDataImporter;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class MovieExcelImportServiceImpl implements MovieExcelImportService {

    private static final String SHEET_MOVIES = "movies";
    private static final String PLACEHOLDER_NULL = "-";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Autowired
    private MovieMapper movieMapper;
    @Autowired
    private ActorMapper actorMapper;
    @Autowired
    private DirectorMapper directorMapper;
    @Autowired
    private GenreMapper genreMapper;
    @Autowired
    private Neo4jDataImporter neo4jDataImporter;
    @Autowired
    private PlatformTransactionManager transactionManager;

    @Override
    public byte[] buildTemplate() {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            Sheet readme = wb.createSheet("README");
            Row r0 = readme.createRow(0);
            r0.createCell(0).setCellValue("字段");
            r0.createCell(1).setCellValue("是否必填");
            r0.createCell(2).setCellValue("说明");
            r0.createCell(3).setCellValue("示例");
            writeReadmeRow(readme, 1, "title", "是", "影片标题", "Inception");
            writeReadmeRow(readme, 2, "releaseDate", "是", "上映日期，格式 yyyy-MM-dd", "2010-07-16");
            writeReadmeRow(readme, 3, "overview", "否", "简介，可为空或使用 -", "A mind-bending thriller");
            writeReadmeRow(readme, 4, "rating", "否", "评分，可为空或使用 -", "8.8");
            writeReadmeRow(readme, 5, "runtime", "否", "时长（分钟），可为空或使用 -", "148");
            writeReadmeRow(readme, 6, "source", "否", "数据来源，可为空或使用 -", "excel");
            writeReadmeRow(readme, 7, "posterUrl", "否", "海报 URL，可为空或使用 -", "https://xx/xx.jpg");
            writeReadmeRow(readme, 8, "actors", "否", "演员名，多个用 | 分隔；可为空或使用 -", "Leonardo DiCaprio|Tom Hardy");
            writeReadmeRow(readme, 9, "directors", "否", "导演名，多个用 | 分隔；可为空或使用 -", "Christopher Nolan");
            writeReadmeRow(readme, 10, "genres", "否", "类型名，多个用 | 分隔；可为空或使用 -", "Sci-Fi|Thriller");

            Sheet movies = wb.createSheet(SHEET_MOVIES);
            Row h = movies.createRow(0);
            String[] headers = new String[]{
                    "title", "releaseDate", "overview", "rating", "runtime",
                    "source", "posterUrl", "actors", "directors", "genres"
            };
            for (int i = 0; i < headers.length; i++) {
                h.createCell(i).setCellValue(headers[i]);
            }
            Row sample = movies.createRow(1);
            sample.createCell(0).setCellValue("Inception");
            sample.createCell(1).setCellValue("2010-07-16");
            sample.createCell(2).setCellValue("A mind-bending thriller");
            sample.createCell(3).setCellValue("8.8");
            sample.createCell(4).setCellValue("148");
            sample.createCell(5).setCellValue("excel");
            sample.createCell(6).setCellValue("https://example.com/inception.jpg");
            sample.createCell(7).setCellValue("Leonardo DiCaprio|Tom Hardy");
            sample.createCell(8).setCellValue("Christopher Nolan");
            sample.createCell(9).setCellValue("Sci-Fi|Thriller");

            for (int i = 0; i < headers.length; i++) {
                movies.autoSizeColumn(i);
            }
            for (int i = 0; i <= 3; i++) {
                readme.autoSizeColumn(i);
            }

            wb.write(bos);
            return bos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("生成导入模板失败", e);
        }
    }

    @Override
    public ImportResult importExcel(InputStream inputStream) {
        ImportResult result = new ImportResult();
        DataFormatter formatter = new DataFormatter();
        TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);
        try (Workbook wb = WorkbookFactory.create(inputStream)) {
            Sheet sheet = wb.getSheet(SHEET_MOVIES);
            if (sheet == null) {
                sheet = wb.getSheetAt(0);
            }
            if (sheet == null) {
                throw new IllegalArgumentException("Excel 中没有可用 sheet");
            }
            Map<String, Integer> headerIndex = parseHeader(sheet.getRow(0), formatter);
            ensureRequiredHeaders(headerIndex, "title", "releaseDate");

            int lastRow = sheet.getLastRowNum();
            for (int rowIdx = 1; rowIdx <= lastRow; rowIdx++) {
                Row row = sheet.getRow(rowIdx);
                if (row == null || isRowEmpty(row, formatter)) {
                    continue;
                }
                result.setTotalRows(result.getTotalRows() + 1);
                try {
                    ParsedRow parsed = parseRow(row, rowIdx + 1, headerIndex, formatter);
                    txTemplate.execute(status -> {
                        upsertMovieWithRelations(parsed, result);
                        return null;
                    });
                } catch (Exception ex) {
                    result.setFailedCount(result.getFailedCount() + 1);
                    result.getErrors().add(new RowError(rowIdx + 1, ex.getMessage()));
                }
            }

            result.setNeo4jSyncTriggered(true);
            try {
                neo4jDataImporter.importAll();
                result.setNeo4jSyncStatus("SUCCESS");
            } catch (Exception e) {
                log.error("导入后同步 Neo4j 失败", e);
                result.setNeo4jSyncStatus("FAILED: " + e.getMessage());
            }

            return result;
        } catch (Exception e) {
            throw new RuntimeException("解析 Excel 失败: " + e.getMessage(), e);
        }
    }

    private void writeReadmeRow(Sheet sheet, int rowNum, String f1, String f2, String f3, String f4) {
        Row row = sheet.createRow(rowNum);
        row.createCell(0).setCellValue(f1);
        row.createCell(1).setCellValue(f2);
        row.createCell(2).setCellValue(f3);
        row.createCell(3).setCellValue(f4);
    }

    private Map<String, Integer> parseHeader(Row header, DataFormatter formatter) {
        if (header == null) {
            throw new IllegalArgumentException("缺少表头行");
        }
        Map<String, Integer> map = new HashMap<>();
        short max = header.getLastCellNum();
        for (int i = 0; i < max; i++) {
            String key = normalizeHeader(formatter.formatCellValue(header.getCell(i)));
            if (!key.isBlank()) {
                map.put(key, i);
            }
        }
        return map;
    }

    private void ensureRequiredHeaders(Map<String, Integer> header, String... required) {
        for (String r : required) {
            if (!header.containsKey(normalizeHeader(r))) {
                throw new IllegalArgumentException("缺少必需列: " + r);
            }
        }
    }

    private ParsedRow parseRow(Row row, int rowNumber, Map<String, Integer> header, DataFormatter formatter) {
        String title = getCellString(row, header, formatter, "title");
        String releaseDateStr = getCellString(row, header, formatter, "releaseDate");
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("第 " + rowNumber + " 行 title 不能为空");
        }
        if (releaseDateStr == null || releaseDateStr.isBlank()) {
            throw new IllegalArgumentException("第 " + rowNumber + " 行 releaseDate 不能为空");
        }
        LocalDate releaseDate = parseDate(releaseDateStr, rowNumber);
        String overview = getCellString(row, header, formatter, "overview");
        BigDecimal rating = parseDecimal(getCellString(row, header, formatter, "rating"), rowNumber, "rating");
        Integer runtime = parseInteger(getCellString(row, header, formatter, "runtime"), rowNumber, "runtime");
        String source = getCellString(row, header, formatter, "source");
        String posterUrl = getCellString(row, header, formatter, "posterUrl");
        List<String> actors = splitNames(getCellString(row, header, formatter, "actors"));
        List<String> directors = splitNames(getCellString(row, header, formatter, "directors"));
        List<String> genres = splitNames(getCellString(row, header, formatter, "genres"));
        return new ParsedRow(title.trim(), releaseDate, overview, rating, runtime, source, posterUrl, actors, directors, genres);
    }

    private void upsertMovieWithRelations(ParsedRow row, ImportResult result) {
        Movie existing = movieMapper.findByTitleAndReleaseDate(row.title, row.releaseDate);
        Movie movie = new Movie();
        if (existing != null) {
            movie.setId(existing.getId());
        }
        movie.setTitle(row.title);
        movie.setReleaseDate(row.releaseDate);
        movie.setOverview(row.overview);
        movie.setRating(row.rating);
        movie.setRuntime(row.runtime);
        movie.setSource(row.source == null ? "excel" : row.source);
        movie.setPosterUrl(row.posterUrl);

        if (existing == null) {
            movieMapper.insert(movie);
            result.setInsertedCount(result.getInsertedCount() + 1);
        } else {
            movieMapper.update(movie);
            result.setUpdatedCount(result.getUpdatedCount() + 1);
        }
        Integer movieId = movie.getId();

        actorMapper.deleteMovieActorByMovieId(movieId);
        directorMapper.deleteMovieDirectorByMovieId(movieId);
        genreMapper.deleteMovieGenreByMovieId(movieId);

        List<Integer> actorIds = ensureActorIds(row.actors);
        List<Integer> directorIds = ensureDirectorIds(row.directors);
        List<Integer> genreIds = ensureGenreIds(row.genres);

        if (!actorIds.isEmpty()) {
            actorMapper.batchInsertMovieActor(movieId, actorIds);
        }
        if (!directorIds.isEmpty()) {
            directorMapper.batchInsertMovieDirector(movieId, directorIds);
        }
        if (!genreIds.isEmpty()) {
            genreMapper.batchInsertMovieGenre(movieId, genreIds);
        }
    }

    private List<Integer> ensureActorIds(List<String> names) {
        List<Integer> ids = new ArrayList<>();
        for (String name : names) {
            Actor actor = actorMapper.findByName(name);
            if (actor == null) {
                actor = new Actor();
                actor.setName(name);
                actorMapper.insert(actor);
            }
            ids.add(actor.getId());
        }
        return ids;
    }

    private List<Integer> ensureDirectorIds(List<String> names) {
        List<Integer> ids = new ArrayList<>();
        for (String name : names) {
            Director director = directorMapper.findByName(name);
            if (director == null) {
                director = new Director();
                director.setName(name);
                directorMapper.insert(director);
            }
            ids.add(director.getId());
        }
        return ids;
    }

    private List<Integer> ensureGenreIds(List<String> names) {
        List<Integer> ids = new ArrayList<>();
        for (String name : names) {
            Genre genre = genreMapper.findByName(name);
            if (genre == null) {
                genre = new Genre();
                genre.setName(name);
                genreMapper.insert(genre);
            }
            ids.add(genre.getId());
        }
        return ids;
    }

    private String getCellString(Row row, Map<String, Integer> header, DataFormatter formatter, String headerName) {
        Integer idx = header.get(normalizeHeader(headerName));
        if (idx == null) {
            return null;
        }
        String raw = formatter.formatCellValue(row.getCell(idx));
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || PLACEHOLDER_NULL.equals(trimmed)) {
            return null;
        }
        return trimmed;
    }

    private String normalizeHeader(String text) {
        if (text == null) return "";
        return text.trim().toLowerCase(Locale.ROOT);
    }

    private boolean isRowEmpty(Row row, DataFormatter formatter) {
        short max = row.getLastCellNum();
        for (int i = 0; i < max; i++) {
            String v = formatter.formatCellValue(row.getCell(i));
            if (v != null && !v.trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private LocalDate parseDate(String value, int rowNumber) {
        try {
            return LocalDate.parse(value, DATE_FMT);
        } catch (Exception e) {
            throw new IllegalArgumentException("第 " + rowNumber + " 行 releaseDate 格式错误，需为 yyyy-MM-dd");
        }
    }

    private BigDecimal parseDecimal(String value, int rowNumber, String field) {
        if (value == null) return null;
        try {
            return new BigDecimal(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("第 " + rowNumber + " 行 " + field + " 数值格式错误");
        }
    }

    private Integer parseInteger(String value, int rowNumber, String field) {
        if (value == null) return null;
        try {
            return Integer.parseInt(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("第 " + rowNumber + " 行 " + field + " 整数格式错误");
        }
    }

    private List<String> splitNames(String value) {
        if (value == null || value.isBlank()) return List.of();
        String[] arr = value.split("\\|");
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (String s : arr) {
            if (s == null) continue;
            String trimmed = s.trim();
            if (!trimmed.isBlank() && !PLACEHOLDER_NULL.equals(trimmed)) {
                set.add(trimmed);
            }
        }
        return new ArrayList<>(set);
    }

    private static class ParsedRow {
        private final String title;
        private final LocalDate releaseDate;
        private final String overview;
        private final BigDecimal rating;
        private final Integer runtime;
        private final String source;
        private final String posterUrl;
        private final List<String> actors;
        private final List<String> directors;
        private final List<String> genres;

        private ParsedRow(
                String title,
                LocalDate releaseDate,
                String overview,
                BigDecimal rating,
                Integer runtime,
                String source,
                String posterUrl,
                List<String> actors,
                List<String> directors,
                List<String> genres
        ) {
            this.title = title;
            this.releaseDate = releaseDate;
            this.overview = overview;
            this.rating = rating;
            this.runtime = runtime;
            this.source = source;
            this.posterUrl = posterUrl;
            this.actors = actors;
            this.directors = directors;
            this.genres = genres;
        }
    }
}
