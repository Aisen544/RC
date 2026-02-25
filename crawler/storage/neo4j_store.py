"""
Neo4j存储模块
将爬取的电影数据存储到Neo4j知识图谱
"""

from neo4j import GraphDatabase
from typing import Optional
from datetime import datetime

from models.movie import MovieDetail
from config import DB_CONFIG
from utils.logger import Logger


class Neo4jStore:
    """Neo4j存储类"""

    def __init__(self):
        self.logger = Logger.get_logger("neo4j_store")
        self.driver = None
        self.connect()

    def connect(self):
        """连接Neo4j数据库"""
        try:
            self.driver = GraphDatabase.driver(
                DB_CONFIG["neo4j"]["uri"],
                auth=(DB_CONFIG["neo4j"]["user"], DB_CONFIG["neo4j"]["password"])
            )
            # 测试连接
            with self.driver.session() as session:
                session.run("RETURN 1")
            self.logger.info("Neo4j数据库连接成功")
        except Exception as e:
            self.logger.error(f"Neo4j数据库连接失败: {str(e)}")
            raise

    def close(self):
        """关闭数据库连接"""
        if self.driver:
            self.driver.close()
            self.logger.info("Neo4j数据库连接已关闭")

    def save_movie_detail(self, movie_detail: MovieDetail, mysql_movie_id: int) -> bool:
        """
        保存电影详情到Neo4j知识图谱

        Args:
            movie_detail: 电影详情对象
            mysql_movie_id: MySQL中的电影ID

        Returns:
            bool: 成功返回True，失败返回False
        """
        try:
            with self.driver.session() as session:
                # 创建电影节点
                session.run("""
                    MERGE (m:Movie {id: $id})
                    SET m.title = $title,
                        m.source = $source,
                        m.source_id = $source_id,
                        m.crawled_at = $crawled_at,
                        m.rating = $rating,
                        m.release_date = $release_date
                """, id=mysql_movie_id,
                   title=movie_detail.title,
                   source=movie_detail.source,
                   source_id=movie_detail.source_id,
                   crawled_at=movie_detail.crawled_at.isoformat() if movie_detail.crawled_at else None,
                   rating=movie_detail.rating,
                   release_date=movie_detail.release_date)

                # 创建导演节点和关系
                if movie_detail.directors:
                    for director_name in movie_detail.directors:
                        self._create_director_and_relation(session, mysql_movie_id, director_name)

                # 创建演员节点和关系
                if movie_detail.actors:
                    for actor_name in movie_detail.actors:
                        self._create_actor_and_relation(session, mysql_movie_id, actor_name)

                # 创建类型节点和关系
                if movie_detail.genres:
                    for genre_name in movie_detail.genres:
                        self._create_genre_and_relation(session, mysql_movie_id, genre_name)

                self.logger.info(f"成功保存电影到Neo4j: {movie_detail.title}")
                return True

        except Exception as e:
            self.logger.error(f"保存电影到Neo4j失败: {str(e)}")
            return False

    def _create_director_and_relation(self, session, movie_id: int, director_name: str):
        """创建导演节点和关系"""
        session.run("""
            MERGE (d:Director {name: $name})
            WITH d
            MATCH (m:Movie {id: $movie_id})
            MERGE (m)-[:DIRECTED_BY]->(d)
        """, name=director_name, movie_id=movie_id)

    def _create_actor_and_relation(self, session, movie_id: int, actor_name: str):
        """创建演员节点和关系"""
        session.run("""
            MERGE (a:Actor {name: $name})
            WITH a
            MATCH (m:Movie {id: $movie_id})
            MERGE (m)-[:ACTED_BY]->(a)
        """, name=actor_name, movie_id=movie_id)

    def _create_genre_and_relation(self, session, movie_id: int, genre_name: str):
        """创建类型节点和关系"""
        session.run("""
            MERGE (g:Genre {name: $name})
            WITH g
            MATCH (m:Movie {id: $movie_id})
            MERGE (m)-[:BELONGS_TO]->(g)
        """, name=genre_name, movie_id=movie_id)

    def get_stats(self) -> dict:
        """获取知识图谱统计信息"""
        try:
            with self.driver.session() as session:
                # 统计节点数
                movie_count = session.run("MATCH (m:Movie) RETURN count(m) as count").single()["count"]
                director_count = session.run("MATCH (d:Director) RETURN count(d) as count").single()["count"]
                actor_count = session.run("MATCH (a:Actor) RETURN count(a) as count").single()["count"]
                genre_count = session.run("MATCH (g:Genre) RETURN count(g) as count").single()["count"]

                # 统计关系数
                directed_count = session.run("MATCH ()-[r:DIRECTED_BY]->() RETURN count(r) as count").single()["count"]
                acted_count = session.run("MATCH ()-[r:ACTED_BY]->() RETURN count(r) as count").single()["count"]
                belong_count = session.run("MATCH ()-[r:BELONGS_TO]->() RETURN count(r) as count").single()["count"]

                return {
                    "nodes": {
                        "movies": movie_count,
                        "directors": director_count,
                        "actors": actor_count,
                        "genres": genre_count
                    },
                    "relationships": {
                        "directed_by": directed_count,
                        "acted_by": acted_count,
                        "belongs_to": belong_count
                    }
                }
        except Exception as e:
            self.logger.error(f"获取统计信息失败: {str(e)}")
            return {}