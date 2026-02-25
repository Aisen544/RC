# -*- coding: utf-8 -*-
"""
测试豆瓣电影详情页面HTML结构
"""

from core.requester import Requester
from utils.logger import Logger
from config import DOUBAN_CONFIG

logger = Logger.get_logger("test")

requester = Requester()

# 使用第一个电影的豆瓣ID
douban_id = "37296908"
url = DOUBAN_CONFIG["base_url"] + DOUBAN_CONFIG["detail_url_template"].format(douban_id)

logger.info(f"请求URL: {url}")

response = requester.get(url)

if response:
    logger.info(f"状态码: {response.status_code}")
    logger.info(f"响应长度: {len(response.text)}")
    
    # 保存HTML到文件
    with open("douban_detail.html", "w", encoding="utf-8", errors="ignore") as f:
        f.write(response.text)
    logger.info("详情页面HTML已保存到 douban_detail.html")
    
    # 查找关键信息
    from bs4 import BeautifulSoup
    soup = BeautifulSoup(response.text, 'html.parser')
    
    # 查找标题
    title = soup.find('h1')
    if title:
        logger.info(f"电影标题: {title.text.strip()}")
    
    # 查找评分
    rating = soup.find('strong', class_='ll rating_num')
    if rating:
        logger.info(f"评分: {rating.text.strip()}")
    
    # 查找导演
    directors = soup.find_all('a', rel='v:directedBy')
    logger.info(f"导演数量: {len(directors)}")
    for i, d in enumerate(directors[:3]):
        logger.info(f"  导演{i+1}: {d.text.strip()}")
    
    # 查找演员
    actors = soup.find_all('a', rel='v:starring')
    logger.info(f"演员数量: {len(actors)}")
    for i, a in enumerate(actors[:3]):
        logger.info(f"  演员{i+1}: {a.text.strip()}")
    
    # 查找类型
    genres = soup.find_all('span', property='v:genre')
    logger.info(f"类型数量: {len(genres)}")
    genre_names = [g.text.strip() for g in genres]
    logger.info(f"类型: {genre_names}")
    
    # 查找简介
    summary = soup.find('span', property='v:summary')
    if summary:
        logger.info(f"简介: {summary.text.strip()[:100]}...")
    
    # 查找所有链接
    links = soup.find_all('a', href=True)
    logger.info(f"总链接数: {len(links)}")
    
    # 查找所有包含"导演"的元素
    director_elements = soup.find_all(text=lambda text: text and '导演' in text)
    logger.info(f"包含'导演'的文本数量: {len(director_elements)}")
    for i, elem in enumerate(director_elements[:3]):
        logger.info(f"  文本{i+1}: {elem.strip()[:100]}")

requester.close()