"""
电影爬虫主程序
支持豆瓣优先、TMDB备用的多源爬取策略
"""

import sys
import io

# 设置控制台编码为 UTF-8（解决 Windows 下中文乱码问题）
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')

from datetime import datetime
from typing import List

from sources.douban import DoubanCrawler
from sources.tmdb import TmdbCrawler
from storage.mysql_store import MySQLStore
from storage.neo4j_store import Neo4jStore
from utils.logger import Logger
from config import CRAWL_LIMITS, TMDB_CONFIG


class CrawlerStats:
    """爬虫统计信息"""

    def __init__(self):
        self.start_time = datetime.now()
        self.end_time = None

        self.total_movies = 0          # 爬取电影总数
        self.new_movies = 0            # 新增电影数
        self.duplicate_movies = 0      # 重复电影数
        self.failed_movies = 0         # 失败电影数

        self.errors: List[str] = []    # 错误列表

    def add_error(self, error: str):
        """添加错误"""
        self.errors.append(error)

    def get_duration(self) -> float:
        """获取运行时长（秒）"""
        if self.end_time:
            return (self.end_time - self.start_time).total_seconds()
        else:
            return (datetime.now() - self.start_time).total_seconds()

    def print_summary(self):
        """打印统计摘要"""
        print("\n" + "=" * 60)
        print("爬虫执行统计")
        print("=" * 60)
        print(f"开始时间: {self.start_time.strftime('%Y-%m-%d %H:%M:%S')}")
        print(f"结束时间: {self.end_time.strftime('%Y-%m-%d %H:%M:%S') if self.end_time else '运行中...'}")
        print(f"运行时长: {self.get_duration():.2f} 秒")
        print("-" * 60)
        print(f"爬取电影总数: {self.total_movies}")
        print(f"新增电影数: {self.new_movies}")
        print(f"重复电影数: {self.duplicate_movies}")
        print(f"失败电影数: {self.failed_movies}")
        print("=" * 60)

        if self.errors:
            print("\n错误列表:")
            for i, error in enumerate(self.errors, 1):
                print(f"{i}. {error}")


def main():
    """主函数"""
    logger = Logger.get_logger("main")
    logger.info("=" * 60)
    logger.info("豆瓣电影爬虫启动")
    logger.info("=" * 60)

    stats = CrawlerStats()

    # 初始化组件
    crawler = None
    mysql_store = None
    neo4j_store = None
    neo4j_available = False

    try:
        # 初始化爬虫
        logger.info("初始化爬虫...")
        crawler = DoubanCrawler()

        # 初始化MySQL存储
        logger.info("连接MySQL数据库...")
        mysql_store = MySQLStore()

        # 初始化Neo4j存储（可选）
        logger.info("连接Neo4j数据库...")
        try:
            neo4j_store = Neo4jStore()
            neo4j_available = True
            logger.info("Neo4j数据库连接成功")
        except Exception as e:
            logger.warning(f"Neo4j数据库连接失败，将只使用MySQL存储: {str(e)}")
            neo4j_available = False

        # 爬取即将上映的电影
        logger.info("开始爬取即将上映的电影...")
        category = "upcoming"
        limit = CRAWL_LIMITS["max_movies_per_run"]

        # 优先尝试豆瓣
        logger.info("尝试豆瓣数据源...")
        movie_details = crawler.crawl_movies_with_details(category, limit)
        source_used = "douban"

        # 如果豆瓣失败或返回空数据，切换到 TMDB 备用
        if not movie_details or len(movie_details) == 0:
            logger.warning("豆瓣爬取失败或无数据，切换到 TMDB 备用数据源...")
            stats.add_error("豆瓣数据源失败，切换 TMDB 备用")
            
            tmdb_crawler = TmdbCrawler()
            movie_details = tmdb_crawler.crawl_new_movies(limit)
            source_used = "tmdb"
            
            if movie_details:
                logger.info(f"TMDB 备用成功，获取到 {len(movie_details)} 部电影")
            else:
                logger.error("TMDB 备用也失败，请检查配置")

        stats.total_movies = len(movie_details)
        logger.info(f"使用数据源: {source_used}，共爬取 {stats.total_movies} 部电影")

        # 保存到数据库
        logger.info("开始保存到数据库...")
        for movie_detail in movie_details:
            try:
                # 保存到MySQL
                success = mysql_store.save_movie_detail(movie_detail)

                if success:
                    stats.new_movies += 1

                    # 获取MySQL中的电影ID
                    movie_id = mysql_store.check_duplicate_by_source_id(
                        movie_detail.source,
                        movie_detail.source_id
                    )

                    # 保存到Neo4j（如果可用）
                    if neo4j_available and movie_id:
                        try:
                            neo4j_store.save_movie_detail(movie_detail, movie_id)
                        except Exception as e:
                            logger.warning(f"保存到Neo4j失败: {str(e)}")
                else:
                    stats.duplicate_movies += 1

            except Exception as e:
                error_msg = f"保存电影失败: {movie_detail.title}, 错误: {str(e)}"
                logger.error(error_msg)
                stats.add_error(error_msg)
                stats.failed_movies += 1

        # 设置结束时间
        stats.end_time = datetime.now()

        # 打印统计信息
        stats.print_summary()

        # 打印Neo4j统计信息（如果可用）
        if neo4j_available and neo4j_store:
            neo4j_stats = neo4j_store.get_stats()
            if neo4j_stats:
                print("\nNeo4j知识图谱统计:")
                print("-" * 60)
                print(f"电影节点: {neo4j_stats['nodes']['movies']}")
                print(f"导演节点: {neo4j_stats['nodes']['directors']}")
                print(f"演员节点: {neo4j_stats['nodes']['actors']}")
                print(f"类型节点: {neo4j_stats['nodes']['genres']}")
                print(f"导演关系: {neo4j_stats['relationships']['directed_by']}")
                print(f"演员关系: {neo4j_stats['relationships']['acted_by']}")
                print(f"类型关系: {neo4j_stats['relationships']['belongs_to']}")
                print("=" * 60)

        logger.info("爬虫执行完成")

    except KeyboardInterrupt:
        logger.warning("用户中断爬虫")
        stats.end_time = datetime.now()
        stats.print_summary()

    except Exception as e:
        logger.error(f"爬虫执行失败: {str(e)}", exc_info=True)
        stats.add_error(f"爬虫执行失败: {str(e)}")
        stats.end_time = datetime.now()
        stats.print_summary()
        sys.exit(1)

    finally:
        # 清理资源
        logger.info("清理资源...")
        if crawler:
            crawler.close()
        if mysql_store:
            mysql_store.close()
        if neo4j_store:
            neo4j_store.close()

        logger.info("爬虫退出")


if __name__ == "__main__":
    main()