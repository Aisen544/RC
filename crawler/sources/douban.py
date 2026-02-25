"""
豆瓣电影爬虫
爬取豆瓣电影的列表和详情
"""

from typing import List, Optional
from datetime import datetime

from models.movie import Movie, MovieDetail
from models.actor import Actor
from models.director import Director
from core.requester import Requester
from core.parser import Parser
from utils.logger import Logger
from config import DOUBAN_CONFIG


class DoubanCrawler:
    """豆瓣电影爬虫类"""

    def __init__(self):
        self.logger = Logger.get_logger("douban_crawler")
        self.requester = Requester()
        self.parser = Parser()
        self.base_url = DOUBAN_CONFIG["base_url"]

    def fetch_upcoming_movies(self, limit: int = 50) -> List[Movie]:
        """
        爬取即将上映的电影

        Args:
            limit: 最多爬取的电影数量

        Returns:
            List[Movie]: 电影列表
        """
        self.logger.info(f"开始爬取即将上映的电影，限制: {limit}")

        url = self.base_url + DOUBAN_CONFIG["upcoming_url"]
        response = self.requester.get(url)

        if not response:
            self.logger.error("获取即将上映电影列表失败")
            return []

        movies = []
        movie_list = self.parser.parse_movie_list(response.text)

        for movie_data in movie_list[:limit]:
            try:
                movie = Movie(
                    title=movie_data.get("title"),
                    source="douban",
                    source_id=movie_data.get("douban_id"),
                    rating=movie_data.get("rating"),
                    release_date=movie_data.get("release_date"),
                    genres=movie_data.get("genres"),
                    crawled_at=datetime.now()
                )
                movies.append(movie)
            except Exception as e:
                self.logger.warning(f"创建电影对象失败: {str(e)}")
                continue

        self.logger.info(f"成功爬取 {len(movies)} 部即将上映的电影")
        return movies

    def fetch_now_playing_movies(self, limit: int = 50) -> List[Movie]:
        """
        爬取正在热映的电影

        Args:
            limit: 最多爬取的电影数量

        Returns:
            List[Movie]: 电影列表
        """
        self.logger.info(f"开始爬取正在热映的电影，限制: {limit}")

        url = self.base_url + DOUBAN_CONFIG["nowplaying_url"]
        response = self.requester.get(url)

        if not response:
            self.logger.error("获取正在热映电影列表失败")
            return []

        # 正在热映的页面结构不同，这里简化处理
        movies = self.parser.parse_movie_list(response.text)

        movie_objects = []
        for movie_data in movies[:limit]:
            try:
                movie = Movie(
                    title=movie_data.get("title"),
                    source="douban",
                    source_id=movie_data.get("douban_id"),
                    rating=movie_data.get("rating"),
                    release_date=movie_data.get("release_date"),
                    genres=movie_data.get("genres"),
                    crawled_at=datetime.now()
                )
                movie_objects.append(movie)
            except Exception as e:
                self.logger.warning(f"创建电影对象失败: {str(e)}")
                continue

        self.logger.info(f"成功爬取 {len(movie_objects)} 部正在热映的电影")
        return movie_objects

    def fetch_movie_detail(self, douban_id: str) -> Optional[MovieDetail]:
        """
        爬取电影详情

        Args:
            douban_id: 豆瓣电影ID

        Returns:
            MovieDetail: 电影详情
        """
        self.logger.info(f"开始爬取电影详情，豆瓣ID: {douban_id}")

        url = self.base_url + DOUBAN_CONFIG["detail_url_template"].format(douban_id)
        response = self.requester.get(url)

        if not response:
            self.logger.error(f"获取电影详情失败，豆瓣ID: {douban_id}")
            return None

        movie_data = self.parser.parse_movie_detail(response.text, douban_id)

        if not movie_data:
            return None

        # 构建演员列表
        actors = []
        if movie_data.get("actors"):
            for actor_name in movie_data["actors"]:
                actors.append(
                    Actor(
                        name=actor_name,
                        source="douban",
                        source_id=None
                    )
                )

        # 构建导演列表
        directors = []
        if movie_data.get("directors"):
            for director_name in movie_data["directors"]:
                directors.append(
                    Director(
                        name=director_name,
                        source="douban",
                        source_id=None
                    )
                )

        # 构建电影详情对象
        movie_detail = MovieDetail(
            title=movie_data.get("title"),
            original_title=movie_data.get("original_title"),
            year=movie_data.get("year"),
            rating=movie_data.get("rating"),
            rating_count=movie_data.get("rating_count"),
            runtime=movie_data.get("runtime"),
            release_date=movie_data.get("release_date"),
            overview=movie_data.get("overview"),
            source="douban",
            source_id=douban_id,
            crawled_at=datetime.now(),
            directors=movie_data.get("directors"),
            actors=movie_data.get("actors"),
            genres=movie_data.get("genres"),
            poster_url=movie_data.get("poster_url"),
            countries=movie_data.get("countries"),
            languages=movie_data.get("languages"),
            actor_details=actors,
            director_details=directors
        )

        self.logger.info(f"成功爬取电影详情: {movie_detail.title}")
        return movie_detail

    def crawl_movies_with_details(self, category: str = "upcoming", limit: int = 50) -> List[MovieDetail]:
        """
        爬取电影列表及其详情
        注意：由于豆瓣详情页需要 JavaScript PoW 验证，这里只使用列表页数据

        Args:
            category: 电影类别（upcoming/nowplaying）
            limit: 最多爬取的电影数量

        Returns:
            List[MovieDetail]: 电影详情列表
        """
        self.logger.info(f"开始爬取电影列表（仅列表页数据），类别: {category}, 限制: {limit}")

        # 先爬取电影列表
        if category == "upcoming":
            movies = self.fetch_upcoming_movies(limit)
        elif category == "nowplaying":
            movies = self.fetch_now_playing_movies(limit)
        else:
            self.logger.error(f"不支持的电影类别: {category}")
            return []

        # 直接使用列表数据构建 MovieDetail 对象
        movie_details = []
        for movie in movies:
            try:
                movie_detail = MovieDetail(
                    title=movie.title,
                    original_title=movie.title,  # 列表页没有原始标题，使用标题
                    year=None,  # 列表页没有年份
                    rating=movie.rating,
                    rating_count=None,  # 列表页没有评分人数
                    runtime=None,  # 列表页没有时长
                    release_date=movie.release_date,
                    overview=None,  # 列表页没有简介
                    source=movie.source,
                    source_id=movie.source_id,
                    crawled_at=movie.crawled_at,
                    directors=None,  # 列表页没有导演
                    actors=None,  # 列表页没有演员
                    genres=movie.genres,  # 列表页有类型
                    poster_url=None,  # 列表页没有海报
                    countries=None,  # 列表页没有国家
                    languages=None,  # 列表页没有语言
                    actor_details=[],
                    director_details=[]
                )
                movie_details.append(movie_detail)
            except Exception as e:
                self.logger.warning(f"构建电影详情对象失败: {str(e)}")
                continue

        self.logger.info(f"成功爬取 {len(movie_details)} 部电影（仅列表页数据）")
        return movie_details

    def close(self):
        """关闭爬虫"""
        self.requester.close()
        self.logger.info("豆瓣爬虫已关闭")