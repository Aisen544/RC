# -*- coding: utf-8 -*-
"""
测试豆瓣页面HTML结构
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
    
    # 查找第一个电影项
    items = soup.find_all('div', class_='item')
    if items:
        first_item = items[0]
        logger.info(f"第一个电影项的HTML:\n{str(first_item)}")
        
        # 查找链接元素
        link = first_item.find('a', class_='thumb')
        if link:
            logger.info(f"\n链接元素属性:")
            for attr, value in link.attrs.items():
                logger.info(f"  {attr}: {value}")
        
        # 查找img元素
        img = first_item.find('img')
        if img:
            logger.info(f"\n图片元素属性:")
            for attr, value in img.attrs.items():
                logger.info(f"  {attr}: {value}")

requester.close()