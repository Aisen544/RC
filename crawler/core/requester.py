"""
HTTP请求模块
提供统一的HTTP请求功能，支持User-Agent轮换、请求延迟、异常重试等
"""

import random
import time
from typing import Optional, Dict, Any
import requests
from requests.exceptions import RequestException, Timeout, ConnectionError

from config import DOUBAN_CONFIG, USER_AGENTS
from utils.logger import Logger


class Requester:
    """HTTP请求类"""

    def __init__(self):
        self.logger = Logger.get_logger("requester")
        self.session = requests.Session()
        self.last_request_time = 0

    def get_random_user_agent(self) -> str:
        """获取随机User-Agent"""
        return random.choice(USER_AGENTS)

    def get_headers(self) -> Dict[str, str]:
        """获取请求头"""
        return {
            "User-Agent": self.get_random_user_agent(),
            "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8",
            "Accept-Language": "zh-CN,zh;q=0.9,en;q=0.8",
            "Accept-Encoding": "gzip, deflate, br",
            "Connection": "keep-alive",
            "Upgrade-Insecure-Requests": "1",
            "Referer": "https://www.douban.com/"
        }

    def _delay_request(self):
        """请求延迟"""
        delay = DOUBAN_CONFIG["request_delay"]
        random_delay = random.uniform(0.5, 1.5)  # 随机延迟

        if delay > 0:
            time.sleep(delay + random_delay)
            self.logger.debug(f"请求延迟 {delay + random_delay:.2f} 秒")

    def request(
        self,
        url: str,
        method: str = "GET",
        params: Optional[Dict[str, Any]] = None,
        data: Optional[Dict[str, Any]] = None,
        headers: Optional[Dict[str, str]] = None,
        timeout: int = None,
        retry: int = None
    ) -> Optional[requests.Response]:
        """
        发送HTTP请求

        Args:
            url: 请求URL
            method: 请求方法（GET/POST）
            params: URL参数
            data: 请求体数据
            headers: 请求头
            timeout: 超时时间（秒）
            retry: 重试次数

        Returns:
            requests.Response: 响应对象，失败返回None
        """
        if timeout is None:
            timeout = DOUBAN_CONFIG["timeout"]

        if retry is None:
            retry = DOUBAN_CONFIG["max_retry"]

        # 合并请求头
        request_headers = self.get_headers()
        if headers:
            request_headers.update(headers)

        # 请求延迟
        self._delay_request()

        # 重试逻辑
        for attempt in range(retry + 1):
            try:
                self.logger.debug(f"请求 {method} {url} (尝试 {attempt + 1}/{retry + 1})")

                response = self.session.request(
                    method=method,
                    url=url,
                    params=params,
                    data=data,
                    headers=request_headers,
                    timeout=timeout
                )

                # 检查响应状态码
                if response.status_code == 200:
                    self.logger.debug(f"请求成功: {url}")
                    # 确保响应内容被正确解压
                    response.encoding = response.apparent_encoding
                    return response
                elif response.status_code == 403:
                    self.logger.warning(f"请求被拒绝 (403): {url}")
                    time.sleep(5)  # 被拒绝时等待更长时间
                elif response.status_code == 404:
                    self.logger.warning(f"页面不存在 (404): {url}")
                    return None
                else:
                    self.logger.warning(f"请求失败，状态码: {response.status_code}, URL: {url}")

            except Timeout:
                self.logger.warning(f"请求超时: {url}")
            except ConnectionError:
                self.logger.warning(f"连接错误: {url}")
            except RequestException as e:
                self.logger.error(f"请求异常: {url}, 错误: {str(e)}")

            # 重试前等待
            if attempt < retry:
                wait_time = 2 ** attempt  # 指数退避
                self.logger.info(f"等待 {wait_time} 秒后重试...")
                time.sleep(wait_time)

        self.logger.error(f"请求失败，已重试 {retry} 次: {url}")
        return None

    def get(self, url: str, params: Optional[Dict[str, Any]] = None, **kwargs) -> Optional[requests.Response]:
        """GET请求"""
        return self.request(url, method="GET", params=params, **kwargs)

    def post(self, url: str, data: Optional[Dict[str, Any]] = None, **kwargs) -> Optional[requests.Response]:
        """POST请求"""
        return self.request(url, method="POST", data=data, **kwargs)

    def close(self):
        """关闭会话"""
        self.session.close()
        self.logger.info("HTTP会话已关闭")