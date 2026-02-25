# -*- coding: utf-8 -*-
"""
测试豆瓣页面解析
"""

from core.requester import Requester
from bs4 import BeautifulSoup
from utils.logger import Logger
from config import DOUBAN_CONFIG

logger = Logger.get_logger("test")

requester = Requester()

url = DOUBAN_CONFIG["base_url"] + DOUBAN_CONFIG["upcoming_url"]
logger.info(f"请求URL: {url}")

response = requester.get(url)

if response:
    soup = BeautifulSoup(response.text, 'html.parser')
    
    # 查找所有可能的容器
    logger.info("=== 查找电影列表容器 ===")
    
    # 尝试不同的选择器
    selectors = [
        ('class="list-item"', soup.find_all(class_='list-item')),
        ('class="item"', soup.find_all(class_='item')),
        ('class="movie-item"', soup.find_all(class_='movie-item')),
        ('data-sid', soup.find_all(attrs={'data-sid': True})),
    ]
    
    for selector_name, elements in selectors:
        logger.info(f"{selector_name}: 找到 {len(elements)} 个元素")
        if elements:
            logger.info(f"第一个元素的HTML: {str(elements[0])[:200]}")
    
    # 查找所有链接
    links = soup.find_all('a', href=True)
    logger.info(f"\n=== 找到 {len(links)} 个链接 ===")
    for i, link in enumerate(links[:5]):
        logger.info(f"链接 {i+1}: {link.get('href')} - {link.text.strip()[:50]}")
    
    # 查找所有包含"电影"的元素
    logger.info("\n=== 查找包含'电影'的元素 ===")
    movie_elements = soup.find_all(text=lambda text: text and '电影' in text)
    logger.info(f"找到 {len(movie_elements)} 个包含'电影'的文本")
    for i, elem in enumerate(movie_elements[:5]):
        logger.info(f"文本 {i+1}: {elem.strip()[:100]}")

requester.close()