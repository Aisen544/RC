# -*- coding: utf-8 -*-
"""
测试豆瓣页面访问
"""

from core.requester import Requester
from utils.logger import Logger
from config import DOUBAN_CONFIG

logger = Logger.get_logger("test")

requester = Requester()

url = DOUBAN_CONFIG["base_url"] + DOUBAN_CONFIG["upcoming_url"]
logger.info(f"请求URL: {url}")

response = requester.get(url)

if response:
    logger.info(f"状态码: {response.status_code}")
    logger.info(f"响应长度: {len(response.text)}")
    logger.info(f"响应编码: {response.encoding}")
    
    # 检查响应头
    logger.info(f"Content-Type: {response.headers.get('Content-Type')}")
    logger.info(f"Content-Encoding: {response.headers.get('Content-Encoding')}")
    
    # 检查是否包含HTML标签
    if "<html" in response.text.lower() or "<div" in response.text.lower():
        logger.info("响应内容包含HTML标签")
    else:
        logger.warning("响应内容不包含HTML标签")

    # 检查是否包含反爬信息
    if "验证" in response.text or "captcha" in response.text.lower():
        logger.warning("可能遇到验证码或反爬机制")
    elif len(response.text) < 1000:
        logger.warning(f"响应内容过短，可能被拒绝")
    else:
        logger.info("响应内容正常")
else:
    logger.error("请求失败")

requester.close()