"""
MySQL存储模块
将爬取的电影数据存储到MySQL数据库
"""

import pymysql
from typing import List, Optional
from datetime import datetime

from models.movie import Movie, MovieDetail
from models.actor import Actor
from models.director import Director
from config import DB_CONFIG
from utils.logger import Logger


class MySQLStore:
    """MySQL存储类"""

    def __init__(self):
        self.logger = Logger.get_logger("mysql_store")
        self.connection = None
        self.connect()

    def connect(self):
        """连接MySQL数据库"""
        try:
            self.connection = pymysql.connect(
                host=DB_CONFIG["mysql"]["host"],
                port=DB_CONFIG["mysql"]["port"],
                user=DB_CONFIG["mysql"]["user"],
                password=DB_CONFIG["mysql"]["password"],
                database=DB_CONFIG["mysql"]["database"],
                charset=DB_CONFIG["mysql"]["charset"],
                cursorclass=pymysql.cursors.DictCursor
            )
            self.logger.info("MySQL数据库连接成功")
        except Exception as e:
            self.logger.error(f"MySQL数据库连接失败: {str(e)}")
            raise

    def close(self):
        """关闭数据库连接"""
        if self.connection:
            self.connection.close()
            self.logger.info("MySQL数据库连接已关闭")

    def check_duplicate_by_source_id(self, source: str, source_id: str) -> bool:
        """
        通过来源ID检查电影是否已存在

        Args:
            source: 数据来源
            source_id: 来源ID

        Returns:
            bool: True表示已存在，False表示不存在
        """
        try:
            with self.connection.cursor() as cursor:
                sql = "SELECT id FROM movie WHERE source = %s AND source_id = %s"
                cursor.execute(sql, (source, source_id))
                result = cursor.fetchone()
                return result is not None
        except Exception as e:
            self.logger.error(f"检查重复失败: {str(e)}")
            return False

    def get_movie_id_by_source_id(self, source: str, source_id: str) -> Optional[int]:
        """
        通过来源ID获取电影ID（若存在）

        Args:
            source: 数据来源
            source_id: 来源ID

        Returns:
            Optional[int]: 电影ID，未找到时返回None
        """
        try:
            with self.connection.cursor() as cursor:
                sql = "SELECT id FROM movie WHERE source = %s AND source_id = %s"
                cursor.execute(sql, (source, source_id))
                result = cursor.fetchone()
                if result:
                    return result["id"]
                return None
        except Exception as e:
            self.logger.error(f"获取电影ID失败: {str(e)}")
            return None

    def get_movie_id_by_title_and_year(self, title: str, release_date: str = None) -> Optional[int]:
        """
        通过标题和上映年份获取电影ID（用于去重）

        Args:
            title: 电影标题
            release_date: 上映日期（YYYY-MM-DD 格式）

        Returns:
            Optional[int]: 电影ID，未找到时返回None
        """
        try:
            with self.connection.cursor() as cursor:
                # 如果有上映日期，使用标题+年份匹配
                if release_date and len(release_date) >= 4:
                    year = release_date[:4]
                    sql = """
                    SELECT id FROM movie 
                    WHERE title = %s AND YEAR(release_date) = %s
                    """
                    cursor.execute(sql, (title, year))
                else:
                    # 没有上映日期，只用标题匹配（可能误判，但总比重复好）
                    sql = "SELECT id FROM movie WHERE title = %s LIMIT 1"
                    cursor.execute(sql, (title,))
                
                result = cursor.fetchone()
                if result:
                    return result["id"]
                return None
        except Exception as e:
            self.logger.error(f"通过标题查找电影ID失败: {str(e)}")
            return None

    def save_movie(self, movie: Movie) -> Optional[int]:
        """
        保存电影

        Args:
            movie: 电影对象

        Returns:
            int: 电影ID，失败返回None
        """
        try:
            with self.connection.cursor() as cursor:
                # 只使用后端当前实际用到的字段，避免依赖 first_imported_at 等可能缺失的列
                sql = """
                INSERT INTO movie (title, release_date, runtime, rating, rating_count,
                                   poster_url, overview, source, imported_at, created_at, updated_at)
                VALUES (%s, %s, %s, %s, %s, %s, %s, %s, NOW(), NOW(), NOW())
                """
                poster_url = getattr(movie, "poster_url", None)
                cursor.execute(
                    sql,
                    (
                        movie.title,
                        movie.release_date,
                        movie.runtime,
                        movie.rating,
                        movie.rating_count,
                        poster_url,
                        movie.overview,
                        movie.source,
                    ),
                )
                self.connection.commit()
                movie_id = cursor.lastrowid
                self.logger.info(f"成功保存电影: {movie.title}, ID: {movie_id}")
                return movie_id
        except Exception as e:
            self.logger.error(f"保存电影失败: {str(e)}")
            self.connection.rollback()
            return None

    def save_director(self, director: Director) -> Optional[int]:
        """
        保存导演

        Args:
            director: 导演对象

        Returns:
            int: 导演ID，失败返回None
        """
        try:
            # 先检查是否已存在
            with self.connection.cursor() as cursor:
                check_sql = "SELECT id FROM director WHERE name = %s"
                cursor.execute(check_sql, (director.name,))
                result = cursor.fetchone()
                if result:
                    return result["id"]

            # 不存在则插入（director 表只有 name, birth_date, nationality, bio 字段）
            with self.connection.cursor() as cursor:
                sql = "INSERT INTO director (name) VALUES (%s)"
                cursor.execute(sql, (director.name,))
                self.connection.commit()
                director_id = cursor.lastrowid
                self.logger.debug(f"成功保存导演: {director.name}, ID: {director_id}")
                return director_id
        except Exception as e:
            self.logger.error(f"保存导演失败: {str(e)}")
            self.connection.rollback()
            return None

    def save_actor(self, actor: Actor) -> Optional[int]:
        """
        保存演员

        Args:
            actor: 演员对象

        Returns:
            int: 演员ID，失败返回None
        """
        try:
            # 先检查是否已存在
            with self.connection.cursor() as cursor:
                check_sql = "SELECT id FROM actor WHERE name = %s"
                cursor.execute(check_sql, (actor.name,))
                result = cursor.fetchone()
                if result:
                    return result["id"]

            # 不存在则插入（actor 表只有 name, birth_date, nationality, gender, bio 字段）
            with self.connection.cursor() as cursor:
                sql = "INSERT INTO actor (name) VALUES (%s)"
                cursor.execute(sql, (actor.name,))
                self.connection.commit()
                actor_id = cursor.lastrowid
                self.logger.debug(f"成功保存演员: {actor.name}, ID: {actor_id}")
                return actor_id
        except Exception as e:
            self.logger.error(f"保存演员失败: {str(e)}")
            self.connection.rollback()
            return None

    def save_movie_director(self, movie_id: int, director_id: int, order: int = 0) -> bool:
        """
        保存电影-导演关联

        Args:
            movie_id: 电影ID
            director_id: 导演ID
            order: 排序

        Returns:
            bool: 成功返回True，失败返回False
        """
        try:
            with self.connection.cursor() as cursor:
                sql = "INSERT INTO movie_director (movie_id, director_id, `order`) VALUES (%s, %s, %s)"
                cursor.execute(sql, (movie_id, director_id, order))
                self.connection.commit()
                return True
        except Exception as e:
            self.logger.error(f"保存电影-导演关联失败: {str(e)}")
            self.connection.rollback()
            return False

    def save_movie_actor(self, movie_id: int, actor_id: int, character_name: str = None, order: int = 0) -> bool:
        """
        保存电影-演员关联

        Args:
            movie_id: 电影ID
            actor_id: 演员ID
            character_name: 角色名称
            order: 排序

        Returns:
            bool: 成功返回True，失败返回False
        """
        try:
            with self.connection.cursor() as cursor:
                sql = "INSERT INTO movie_actor (movie_id, actor_id, character_name, `order`) VALUES (%s, %s, %s, %s)"
                cursor.execute(sql, (movie_id, actor_id, character_name, order))
                self.connection.commit()
                return True
        except Exception as e:
            self.logger.error(f"保存电影-演员关联失败: {str(e)}")
            self.connection.rollback()
            return False

    def save_movie_genre(self, movie_id: int, genre_name: str) -> bool:
        """
        保存电影-类型关联

        Args:
            movie_id: 电影ID
            genre_name: 类型名称

        Returns:
            bool: 成功返回True，失败返回False
        """
        try:
            # 先获取或创建类型
            genre_id = self._get_or_create_genre(genre_name)
            if genre_id is None:
                return False

            # 保存关联
            with self.connection.cursor() as cursor:
                sql = "INSERT INTO movie_genre (movie_id, genre_id) VALUES (%s, %s)"
                cursor.execute(sql, (movie_id, genre_id))
                self.connection.commit()
                return True
        except Exception as e:
            self.logger.error(f"保存电影-类型关联失败: {str(e)}")
            self.connection.rollback()
            return False

    def _get_or_create_genre(self, genre_name: str) -> Optional[int]:
        """获取或创建类型"""
        try:
            with self.connection.cursor() as cursor:
                # 先检查是否已存在
                check_sql = "SELECT id FROM genre WHERE name = %s"
                cursor.execute(check_sql, (genre_name,))
                result = cursor.fetchone()
                if result:
                    return result["id"]

                # 不存在则插入（genre表只有name和description字段）
                sql = "INSERT INTO genre (name, description) VALUES (%s, %s)"
                cursor.execute(sql, (genre_name, genre_name))
                self.connection.commit()
                return cursor.lastrowid
        except Exception as e:
            self.logger.error(f"获取或创建类型失败: {str(e)}")
            return None

    def save_movie_detail(self, movie_detail: MovieDetail) -> bool:
        """
        保存电影详情（包含所有关联信息）

        Args:
            movie_detail: 电影详情对象

        Returns:
            bool: 成功返回True，失败返回False
        """
        try:
            # 统一将来源标记为 crawler，方便后端根据 source 区分新片数据
            movie_detail.source = "crawler"

            # 使用标题+年份去重（不依赖 source_id）
            existing_movie_id = self.get_movie_id_by_title_and_year(
                movie_detail.title, 
                movie_detail.release_date
            )

            if existing_movie_id:
                self.logger.info(f"电影已存在（标题+年份匹配），执行更新: {movie_detail.title}")
                # 已存在时，更新评分、简介、基本信息以及导入时间和海报
                with self.connection.cursor() as cursor:
                    sql = """
                    UPDATE movie
                    SET rating = %s,
                        rating_count = %s,
                        overview = %s,
                        release_date = %s,
                        runtime = %s,
                        poster_url = %s,
                        imported_at = NOW(),
                        updated_at = NOW()
                    WHERE id = %s
                    """
                    cursor.execute(
                        sql,
                        (
                            movie_detail.rating,
                            movie_detail.rating_count,
                            movie_detail.overview,
                            movie_detail.release_date,
                            movie_detail.runtime,
                            getattr(movie_detail, "poster_url", None),
                            existing_movie_id,
                        ),
                    )
                    self.connection.commit()
                    movie_id = existing_movie_id
            else:
                self.logger.info(f"新电影，执行插入: {movie_detail.title}")
                # 不存在则插入新电影
                movie_id = self.save_movie(movie_detail)
                if not movie_id:
                    return False

            # 保存导演和关联（先删除旧的关联再重新插入，避免重复）
            if movie_detail.directors:
                # 删除旧的导演关联
                self._delete_movie_directors(movie_id)
                for i, director_name in enumerate(movie_detail.directors):
                    director = Director(name=director_name, source=movie_detail.source)
                    director_id = self.save_director(director)
                    if director_id:
                        self.save_movie_director(movie_id, director_id, order=i)

            # 保存演员和关联
            if movie_detail.actors:
                # 删除旧的演员关联
                self._delete_movie_actors(movie_id)
                for i, actor_name in enumerate(movie_detail.actors):
                    actor = Actor(name=actor_name, source=movie_detail.source)
                    actor_id = self.save_actor(actor)
                    if actor_id:
                        character_name = None
                        if movie_detail.actor_details and i < len(movie_detail.actor_details):
                            character_name = movie_detail.actor_details[i].character_name
                        self.save_movie_actor(movie_id, actor_id, character_name, order=i)

            # 保存类型和关联
            if movie_detail.genres:
                # 删除旧的类型关联
                self._delete_movie_genres(movie_id)
                for genre_name in movie_detail.genres:
                    self.save_movie_genre(movie_id, genre_name)

            self.logger.info(f"成功保存电影详情: {movie_detail.title}")
            return True

        except Exception as e:
            self.logger.error(f"保存电影详情失败: {str(e)}")
            return False

    def _delete_movie_directors(self, movie_id: int) -> bool:
        """删除电影-导演关联"""
        try:
            with self.connection.cursor() as cursor:
                sql = "DELETE FROM movie_director WHERE movie_id = %s"
                cursor.execute(sql, (movie_id,))
                self.connection.commit()
                return True
        except Exception as e:
            self.logger.error(f"删除电影-导演关联失败: {str(e)}")
            return False

    def _delete_movie_actors(self, movie_id: int) -> bool:
        """删除电影-演员关联"""
        try:
            with self.connection.cursor() as cursor:
                sql = "DELETE FROM movie_actor WHERE movie_id = %s"
                cursor.execute(sql, (movie_id,))
                self.connection.commit()
                return True
        except Exception as e:
            self.logger.error(f"删除电影-演员关联失败: {str(e)}")
            return False

    def _delete_movie_genres(self, movie_id: int) -> bool:
        """删除电影-类型关联"""
        try:
            with self.connection.cursor() as cursor:
                sql = "DELETE FROM movie_genre WHERE movie_id = %s"
                cursor.execute(sql, (movie_id,))
                self.connection.commit()
                return True
        except Exception as e:
            self.logger.error(f"删除电影-类型关联失败: {str(e)}")
            return False