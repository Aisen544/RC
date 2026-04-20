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


def _parse_retry_after_seconds(response) -> int:
    """解析 Retry-After（秒），无效时返回默认值。"""
    ra = response.headers.get("Retry-After")
    if not ra:
        return 15
    try:
        return min(max(int(ra), 5), 120)
    except ValueError:
        return 15


class Requester:
    """HTTP请求类"""

    def __init__(self):
        self.logger = Logger.get_logger("requester")
        self.session = requests.Session()
        self.last_request_time = 0
        self.proxies = None
        p = DOUBAN_CONFIG.get("proxies")
        if isinstance(p, dict) and p:
            self.proxies = p
        elif isinstance(p, str) and p.strip():
            u = p.strip()
            self.proxies = {"http": u, "https": u}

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

        self.logger.info(f"开始请求: {method} {url}")

        # 重试逻辑
        for attempt in range(retry + 1):
            try:
                self.logger.debug(f"请求尝试 {attempt + 1}/{retry + 1}")
                
                start_time = time.time()
                req_kw = dict(
                    method=method,
                    url=url,
                    params=params,
                    data=data,
                    headers=request_headers,
                    timeout=timeout,
                )
                if self.proxies:
                    req_kw["proxies"] = self.proxies
                response = self.session.request(**req_kw)
                elapsed = time.time() - start_time
                
                self.logger.info(f"响应状态码: {response.status_code}, 耗时: {elapsed:.2f}秒")

                # 检查响应状态码
                if response.status_code == 200:
                    self.logger.info(f"请求成功: {url}")
                    # 确保响应内容被正确解压
                    response.encoding = response.apparent_encoding
                    return response
                elif response.status_code == 403:
                    self.logger.warning(f"请求被拒绝 (403 Forbidden): {url}")
                    self.logger.warning("可能原因: 1.IP被封 2.需要登录 3.反爬机制")
                    time.sleep(5)  # 被拒绝时等待更长时间
                elif response.status_code == 404:
                    self.logger.warning(f"页面不存在 (404 Not Found): {url}")
                    self.logger.warning("可能原因: 1.URL已变更 2.页面已删除")
                    return None
                elif response.status_code == 429:
                    wait = _parse_retry_after_seconds(response)
                    self.logger.warning(
                        f"请求过于频繁 (429 Too Many Requests): {url}，等待 {wait}s 后重试（第 {attempt + 1} 次）"
                    )
                    time.sleep(wait)
                    if attempt < retry:
                        continue
                    return None
                else:
                    self.logger.warning(f"请求失败，状态码: {response.status_code}")
                    self.logger.debug(f"响应内容: {response.text[:500]}")

            except Timeout:
                self.logger.warning(f"请求超时 ({timeout}秒): {url}")
            except ConnectionError as e:
                self.logger.warning(f"连接错误: {url}")
                self.logger.debug(f"详细错误: {str(e)}")
            except RequestException as e:
                self.logger.error(f"请求异常: {url}")
                self.logger.error(f"错误类型: {type(e).__name__}")
                self.logger.error(f"详细错误: {str(e)}")

            # 重试前等待
            if attempt < retry:
                wait_time = 2 ** attempt  # 指数退避
                self.logger.info(f"等待 {wait_time} 秒后重试...")
                time.sleep(wait_time)

        self.logger.error(f"请求最终失败，已重试 {retry} 次: {url}")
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