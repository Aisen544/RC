package com.lv.rc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import com.lv.rc.security.jwt.JwtAuthenticationFilter;
import com.lv.rc.security.jwt.JwtService;

import java.util.Arrays;

/**
 * Spring Security 配置
 * 除 `/api/admin/**` 外，其余接口保持公开访问。
 * `/api/admin/**` 采用 JWT + RBAC 校验（ROLE_ADMIN）。
 * 配置 CORS 跨域支持
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final JwtService jwtService;

    public SecurityConfig(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // 禁用 CSRF
            .csrf().disable()
            // 配置 CORS
            .cors().configurationSource(corsConfigurationSource())
            .and()
            .sessionManagement()
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeRequests()
            // 放行 OPTIONS 预检请求
            .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            // 放行登录接口
            .antMatchers("/api/admin/login").permitAll()
            // 管理员后台接口需要 ADMIN 权限
            .antMatchers("/api/admin/**").hasRole("ADMIN")
            // 电影 CRUD 中的管理员操作需要 ADMIN 权限
            .antMatchers(HttpMethod.POST, "/api/movies").hasRole("ADMIN")
            .antMatchers(HttpMethod.PUT, "/api/movies/**").hasRole("ADMIN")
            .antMatchers(HttpMethod.DELETE, "/api/movies/**").hasRole("ADMIN")
            // 普通用户鉴权入口放行（登录后会拿到 token）
            .antMatchers("/api/users/login", "/api/users/register").permitAll()
            .antMatchers("/api/users/check-username/**", "/api/users/check-email/**").permitAll()
            // 其余接口保持公开访问
            .anyRequest().permitAll();

        http.addFilterBefore(new JwtAuthenticationFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
    }

    /**
     * CORS 配置源
     * 允许前端跨域访问后端 API
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173", "http://127.0.0.1:5173", "http://localhost:5174", "http://127.0.0.1:5174"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * 密码编码器 Bean
     * 用于 UserService 中的密码加密
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}