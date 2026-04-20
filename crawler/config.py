"""
豆瓣电影爬虫配置文件
"""

import os

# 项目根目录
BASE_DIR = os.path.dirname(os.path.abspath(__file__))

# 数据库配置
DB_CONFIG = {
    "mysql": {
        "host": "localhost",
        "port": 3306,
        "user": "root",
        "password": "123456",
        "database": "rc_movie",
        "charset": "utf8mb4"
    },
    "neo4j": {
        "uri": "bolt://localhost:7687",
        "user": "neo4j",
        "password": "Anq@16731"
    }
}

# 豆瓣爬虫配置
DOUBAN_CONFIG = {
    "base_url": "https://movie.douban.com",
    "upcoming_url": "/cinema/later/beijing/",
    "nowplaying_url": "/cinema/nowplaying/",
    "chart_url": "/chart",
    "detail_url_template": "/subject/{}/",
    "request_delay": 2,  # 请求延迟（秒）
    "max_retry": 3,      # 最大重试次数
    "timeout": 10,       # 请求超时（秒）
    # 可选 HTTP/HTTPS 代理，例如 Clash: http://127.0.0.1:7890；也可设置环境变量 DOUBAN_HTTP_PROXY
    "proxies": (os.environ.get("DOUBAN_HTTP_PROXY") or "").strip() or None,
}

# TMDB API 配置（备用数据源）
TMDB_CONFIG = {
    "api_key": "805ca98fb8a5d2c9ac85269069f80371",  # TMDB API Key
    "base_url": "https://api.themoviedb.org/3",
    "image_base_url": "https://image.tmdb.org/t/p/w500",
    "language": "zh-CN",  #
    "timeout": 10,
    "max_retry": 3,
    # 代理配置（Clash for Windows 默认端口）
    "proxies": {
        "http": "http://127.0.0.1:7890",
        "https": "http://127.0.0.1:7890"
    }
}

# User-Agent池
USER_AGENTS = [
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:121.0) Gecko/20100101 Firefox/121.0",
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.2 Safari/605.1.15",
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
]

# 调度配置
SCHEDULE_CONFIG = {
    "daily_time": "4:00",  # 每天凌晨4点爬取
    "interval_hours": 1    # 或每1小时爬取一次
}

# 日志配置
LOG_CONFIG = {
    "level": "DEBUG",  # 改为 DEBUG 级别
    "format": "%(asctime)s - %(name)s - %(levelname)s - %(message)s",
    "file": os.path.join(BASE_DIR, "../logs/crawler.log"),
    "max_bytes": 10 * 1024 * 1024,  # 10MB
    "backup_count": 5,
    "console_level": "DEBUG"  # 控制台也输出 DEBUG
}

# 爬取限制
CRAWL_LIMITS = {
    "max_movies_per_run": 50,  # 每次最多爬取50部电影
    "max_concurrent_requests": 3  # 最大并发请求数
}