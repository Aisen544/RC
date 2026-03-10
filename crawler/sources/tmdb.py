# -*- coding: utf-8 -*-
"""
TMDB API 数据源（备用）
The Movie Database - 免费开放的电影数据库API
文档: https://developers.themoviedb.org/3
"""

from typing import List, Optional, Dict, Any
from datetime import datetime
import requests

# 禁用 SSL 警告（代理兼容性）
try:
    import urllib3
    urllib3.disable_warnings(urllib3.exceptions.InsecureRequestWarning)
except ImportError:
    # 使用 requests 内置的 urllib3
    from requests.packages.urllib3.exceptions import InsecureRequestWarning
    requests.packages.urllib3.disable_warnings(InsecureRequestWarning)

from models.movie import Movie, MovieDetail
from models.actor import Actor
from models.director import Director
from utils.logger import Logger
from config import TMDB_CONFIG


class TmdbCrawler:
    """TMDB API 爬虫类（备用数据源）"""

    def __init__(self, api_key: str = None):
        self.logger = Logger.get_logger("tmdb_crawler")
        self.api_key = api_key or TMDB_CONFIG.get("api_key", "")
        self.base_url = TMDB_CONFIG["base_url"]
        self.image_base_url = TMDB_CONFIG["image_base_url"]
        self.language = TMDB_CONFIG["language"]
        self.timeout = TMDB_CONFIG["timeout"]

        if not self.api_key:
            self.logger.warning("TMDB API Key 未配置，请在 config.py 中设置")

    def _request(self, endpoint: str, params: Dict = None) -> Optional[Dict]:
        """
        发送 API 请求

        Args:
            endpoint: API 端点
            params: 请求参数

        Returns:
            JSON 响应数据
        """
        if not self.api_key:
            self.logger.error("TMDB API Key 未配置")
            return None

        url = f"{self.base_url}{endpoint}"
        default_params = {
            "api_key": self.api_key,
            "language": self.language
        }
        if params:
            default_params.update(params)

        # 获取代理配置
        proxies = TMDB_CONFIG.get("proxies", {})
        
        self.logger.debug(f"请求URL: {url}")
        self.logger.debug(f"请求参数: {default_params}")
        if proxies:
            self.logger.debug(f"使用代理: {proxies}")

        try:
            self.logger.info(f"正在请求 TMDB API: {endpoint}")
            response = requests.get(
                url, 
                params=default_params, 
                timeout=self.timeout,
                proxies=proxies if proxies else None,
                verify=False  # 禁用 SSL 验证以兼容代理
            )
            
            self.logger.debug(f"响应状态码: {response.status_code}")
            response.raise_for_status()
            
            data = response.json()
            self.logger.info(f"TMDB API 请求成功: {endpoint}")
            return data
            
        except requests.exceptions.Timeout as e:
            self.logger.error(f"TMDB API 请求超时: {endpoint}")
            self.logger.error(f"超时时间: {self.timeout}秒")
            self.logger.error(f"可能原因: 1.网络问题 2.TMDB被墙 3.需要配置代理")
            return None
        except requests.exceptions.ConnectionError as e:
            self.logger.error(f"TMDB API 连接失败: {endpoint}")
            self.logger.error(f"详细错误: {str(e)}")
            return None
        except requests.exceptions.RequestException as e:
            self.logger.error(f"TMDB API 请求失败: {endpoint}")
            self.logger.error(f"错误类型: {type(e).__name__}")
            self.logger.error(f"详细错误: {str(e)}")
            return None

    def get_now_playing(self, page: int = 1) -> List[MovieDetail]:
        """
        获取正在上映的电影

        Args:
            page: 页码

        Returns:
            电影列表
        """
        self.logger.info(f"获取正在上映电影，页码: {page}")

        data = self._request("/movie/now_playing", {"page": page})
        if not data:
            return []

        movies = []
        for item in data.get("results", []):
            movie = self._parse_movie(item)
            if movie:
                movies.append(movie)

        self.logger.info(f"获取到 {len(movies)} 部正在上映电影")
        return movies

    def get_upcoming(self, page: int = 1) -> List[MovieDetail]:
        """
        获取即将上映的电影

        Args:
            page: 页码

        Returns:
            电影列表
        """
        self.logger.info(f"获取即将上映电影，页码: {page}")

        data = self._request("/movie/upcoming", {"page": page})
        if not data:
            return []

        movies = []
        for item in data.get("results", []):
            movie = self._parse_movie(item)
            if movie:
                movies.append(movie)

        self.logger.info(f"获取到 {len(movies)} 部即将上映电影")
        return movies

    def get_movie_detail(self, movie_id: int) -> Optional[MovieDetail]:
        """
        获取电影详情

        Args:
            movie_id: TMDB 电影 ID

        Returns:
            电影详情
        """
        self.logger.info(f"获取电影详情，ID: {movie_id}")

        # 获取基本信息
        data = self._request(f"/movie/{movie_id}")
        if not data:
            return None

        # 获取演员和导演信息
        credits = self._request(f"/movie/{movie_id}/credits")

        return self._parse_movie_detail(data, credits)

    def get_movie_credits(self, movie_id: int) -> Optional[Dict]:
        """
        获取电影的演员和导演信息

        Args:
            movie_id: TMDB 电影 ID

        Returns:
            包含 cast 和 crew 的字典
        """
        return self._request(f"/movie/{movie_id}/credits")

    def search_movie(self, query: str, page: int = 1) -> List[Movie]:
        """
        搜索电影

        Args:
            query: 搜索关键词
            page: 页码

        Returns:
            电影列表
        """
        self.logger.info(f"搜索电影: {query}")

        data = self._request("/search/movie", {"query": query, "page": page})
        if not data:
            return []

        movies = []
        for item in data.get("results", []):
            movie = Movie(
                title=item.get("title"),
                original_title=item.get("original_title"),
                year=item.get("release_date", "")[:4] if item.get("release_date") else None,
                rating=item.get("vote_average"),
                rating_count=item.get("vote_count"),
                release_date=item.get("release_date"),
                overview=item.get("overview"),
                source="tmdb",
                source_id=str(item.get("id")),
                crawled_at=datetime.now()
            )
            movies.append(movie)

        return movies

    def _parse_movie(self, data: Dict) -> Optional[MovieDetail]:
        """
        解析电影基础数据

        Args:
            data: API 返回的电影数据

        Returns:
            MovieDetail 对象
        """
        try:
            poster_path = data.get("poster_path")
            poster_url = f"{self.image_base_url}{poster_path}" if poster_path else None

            # 解析类型
            genre_ids = data.get("genre_ids", [])
            genres = self._get_genre_names(genre_ids)

            return MovieDetail(
                title=data.get("title"),
                original_title=data.get("original_title"),
                year=data.get("release_date", "")[:4] if data.get("release_date") else None,
                rating=data.get("vote_average"),
                rating_count=data.get("vote_count"),
                release_date=data.get("release_date"),
                overview=data.get("overview"),
                poster_url=poster_url,
                genres=genres,
                source="tmdb",
                source_id=str(data.get("id")),
                crawled_at=datetime.now()
            )
        except Exception as e:
            self.logger.warning(f"解析电影数据失败: {str(e)}")
            return None

    def _parse_movie_detail(self, data: Dict, credits: Dict = None) -> MovieDetail:
        """
        解析电影详情数据

        Args:
            data: 电影基本数据
            credits: 演职员数据

        Returns:
            MovieDetail 对象
        """
        try:
            poster_path = data.get("poster_path")
            poster_url = f"{self.image_base_url}{poster_path}" if poster_path else None

            # 解析类型
            genres = [g.get("name") for g in data.get("genres", [])]

            # 解析国家
            countries = [c.get("name") for c in data.get("production_countries", [])]

            # 解析语言
            languages = [l.get("name") for l in data.get("spoken_languages", [])]

            # 解析演员和导演
            actors = []
            directors = []
            actor_details = []
            director_details = []

            if credits:
                # 演员（取前10个）
                for cast in credits.get("cast", [])[:10]:
                    actors.append(cast.get("name"))
                    actor_details.append(Actor(
                        name=cast.get("name"),
                        source="tmdb",
                        source_id=str(cast.get("id"))
                    ))

                # 导演
                for crew in credits.get("crew", []):
                    if crew.get("job") == "Director":
                        directors.append(crew.get("name"))
                        director_details.append(Director(
                            name=crew.get("name"),
                            source="tmdb",
                            source_id=str(crew.get("id"))
                        ))

            return MovieDetail(
                title=data.get("title"),
                original_title=data.get("original_title"),
                year=data.get("release_date", "")[:4] if data.get("release_date") else None,
                rating=data.get("vote_average"),
                rating_count=data.get("vote_count"),
                runtime=data.get("runtime"),
                release_date=data.get("release_date"),
                overview=data.get("overview"),
                poster_url=poster_url,
                genres=genres,
                countries=countries,
                languages=languages,
                directors=directors,
                actors=actors,
                actor_details=actor_details,
                director_details=director_details,
                source="tmdb",
                source_id=str(data.get("id")),
                crawled_at=datetime.now()
            )
        except Exception as e:
            self.logger.warning(f"解析电影详情失败: {str(e)}")
            return None

    def _get_genre_names(self, genre_ids: List[int]) -> List[str]:
        """
        将类型 ID 转换为名称

        Args:
            genre_ids: 类型 ID 列表

        Returns:
            类型名称列表
        """
        # TMDB 常用类型映射
        genre_map = {
            28: "动作",
            12: "冒险",
            16: "动画",
            35: "喜剧",
            80: "犯罪",
            99: "纪录",
            18: "剧情",
            10751: "家庭",
            14: "奇幻",
            36: "历史",
            27: "恐怖",
            10402: "音乐",
            9648: "悬疑",
            10749: "爱情",
            878: "科幻",
            10770: "电视电影",
            53: "惊悚",
            10752: "战争",
            37: "西部"
        }
        return [genre_map.get(gid, str(gid)) for gid in genre_ids]

    def crawl_new_movies(self, limit: int = 50) -> List[MovieDetail]:
        """
        爬取新电影（正在上映 + 即将上映）

        Args:
            limit: 最大数量

        Returns:
            电影列表
        """
        self.logger.info(f"开始爬取新电影，限制: {limit}")

        movies = []

        # 获取正在上映
        now_playing = self.get_now_playing()
        movies.extend(now_playing)

        # 如果数量不够，继续获取即将上映
        if len(movies) < limit:
            upcoming = self.get_upcoming()
            movies.extend(upcoming)

        # 获取详情（可选，增加请求次数）
        # 这里简化处理，只返回列表数据
        # 如需完整详情，可以遍历 movies 调用 get_movie_detail

        return movies[:limit]
