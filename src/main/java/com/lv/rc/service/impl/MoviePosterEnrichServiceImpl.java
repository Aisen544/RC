package com.lv.rc.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lv.rc.entity.Movie;
import com.lv.rc.mapper.MovieMapper;
import com.lv.rc.service.MoviePosterEnrichService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;

/**
 * 使用 TMDB 接口为缺失海报的电影补全海报地址
 */
@Slf4j
@Service
public class MoviePosterEnrichServiceImpl implements MoviePosterEnrichService {

    private final MovieMapper movieMapper;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${rc.tmdb.api-key:}")
    private String tmdbApiKey;

    @Value("${rc.tmdb.image-base-url:https://image.tmdb.org/t/p/w500}")
    private String tmdbImageBaseUrl;

    public MoviePosterEnrichServiceImpl(MovieMapper movieMapper) {
        this.movieMapper = movieMapper;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public int enrichMissingPosters(int limit) {
        if (tmdbApiKey == null || tmdbApiKey.isEmpty()) {
            log.warn("未配置 rc.tmdb.api-key，跳过电影海报补全");
            return 0;
        }

        List<Movie> movies = movieMapper.findMoviesWithoutPoster();
        if (movies.isEmpty()) {
            log.info("没有需要补全海报的电影");
            return 0;
        }

        int processed = 0;
        int updated = 0;

        for (Movie movie : movies) {
            if (processed >= limit) {
                break;
            }
            processed++;

            try {
                String posterUrl = fetchPosterFromTmdb(movie);
                if (posterUrl != null && !posterUrl.isEmpty()) {
                    int rows = movieMapper.updatePosterUrl(movie.getId(), posterUrl);
                    if (rows > 0) {
                        updated++;
                        log.info("为电影 [{}] 补全海报: {}", movie.getTitle(), posterUrl);
                    }
                }
            } catch (Exception e) {
                log.warn("为电影 [{}] 补全海报失败: {}", movie.getTitle(), e.getMessage());
            }
        }

        log.info("电影海报补全完成，本次处理 {} 条，成功更新 {} 条", processed, updated);
        return updated;
    }

    private String fetchPosterFromTmdb(Movie movie) {
        String title = movie.getTitle();
        if (title == null || title.isEmpty()) {
            return null;
        }

        UriComponentsBuilder builder = UriComponentsBuilder
                .fromHttpUrl("https://api.themoviedb.org/3/search/movie")
                .queryParam("api_key", tmdbApiKey)
                .queryParam("query", title)
                .queryParam("language", "zh-CN")
                .queryParam("include_adult", false);

        LocalDate releaseDate = movie.getReleaseDate();
        if (releaseDate != null) {
            builder.queryParam("year", releaseDate.getYear());
        }

        String url = builder.toUriString();
        try {
            String body = restTemplate.getForObject(url, String.class);
            if (body == null) {
                return null;
            }

            JsonNode root = objectMapper.readTree(body);
            JsonNode results = root.path("results");
            if (!results.isArray() || results.size() == 0) {
                return null;
            }

            JsonNode first = results.get(0);
            String posterPath = first.path("poster_path").asText(null);
            if (posterPath == null || posterPath.isEmpty() || "null".equals(posterPath)) {
                return null;
            }
            return tmdbImageBaseUrl + posterPath;
        } catch (Exception e) {
            log.warn("调用 TMDB 搜索接口失败, title={}, error={}", title, e.getMessage());
            return null;
        }
    }
}

