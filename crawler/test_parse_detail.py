# -*- coding: utf-8 -*-
"""
测试豆瓣页面解析详情
"""

from core.requester import Requester
from core.parser import Parser
from utils.logger import Logger
from config import DOUBAN_CONFIG

logger = Logger.get_logger("test")

requester = Requester()
parser = Parser()

url = DOUBAN_CONFIG["base_url"] + DOUBAN_CONFIG["upcoming_url"]
logger.info(f"请求URL: {url}")

response = requester.get(url)

if response:
    movies = parser.parse_movie_list(response.text)
    logger.info(f"解析结果: {len(movies)} 部电影")
    
    for i, movie in enumerate(movies[:5]):
        logger.info(f"电影 {i+1}: {movie}")

requester.close()