"""
页面解析模块
使用BeautifulSoup解析豆瓣电影HTML页面
"""

from typing import List, Dict, Any, Optional
from bs4 import BeautifulSoup
import re

from utils.logger import Logger


class Parser:
    """页面解析类"""

    def __init__(self):
        self.logger = Logger.get_logger("parser")

    def parse_movie_list(self, html: str) -> List[Dict[str, Any]]:
        """
        解析电影列表页面

        Args:
            html: HTML内容

        Returns:
            List[Dict]: 电影列表
        """
        soup = BeautifulSoup(html, 'html.parser')  
        movies = []

        try:
            # 豆瓣即将上映电影列表解析
            list_items = soup.find_all('div', class_='item')

            for item in list_items:
                try:
                    movie = self._parse_list_item(item)
                    if movie:
                        movies.append(movie)
                except Exception as e:
                    self.logger.warning(f"解析电影列表项失败: {str(e)}")
                    continue

            self.logger.info(f"成功解析 {len(movies)} 部电影")

        except Exception as e:
            self.logger.error(f"解析电影列表失败: {str(e)}")

        return movies

    def _parse_list_item(self, item) -> Optional[Dict[str, Any]]:
        """解析单个电影列表项"""
        try:
            # 提取电影链接和豆瓣ID
            link_elem = item.find('a', class_='thumb')
            douban_id = None
            if link_elem and link_elem.get('href'):
                match = re.search(r'/subject/(\d+)/', link_elem.get('href'))
                if match:
                    douban_id = match.group(1)

            # 提取电影标题（从intro/h3/a中）
            title = None
            intro_div = item.find('div', class_='intro')
            if intro_div:
                h3_elem = intro_div.find('h3')
                if h3_elem:
                    title_link = h3_elem.find('a')
                    if title_link:
                        title = title_link.text.strip()

            # 提取海报URL
            img_elem = item.find('img')
            poster_url = img_elem.get('src') if img_elem else None

            # 提取上映日期（第一个li.dt）
            date_elem = item.find('li', class_='dt')
            release_date_raw = date_elem.text.strip() if date_elem else None
            release_date = self._convert_chinese_date(release_date_raw)

            # 提取类型（第二个li.dt，包含"/"的）
            dt_elements = item.find_all('li', class_='dt')
            genres = []
            if len(dt_elements) >= 2:
                genre_text = dt_elements[1].text.strip()
                if '/' in genre_text:
                    genres = [g.strip() for g in genre_text.split('/') if g.strip()]

            # 提取评分（豆瓣列表页可能没有评分）
            rating = None

            if title and douban_id:
                return {
                    "title": title,
                    "douban_id": douban_id,
                    "rating": rating,
                    "release_date": release_date,
                    "genres": genres,
                    "poster_url": poster_url
                }

        except Exception as e:
            self.logger.warning(f"解析列表项失败: {str(e)}")

        return None

    def parse_movie_detail(self, html: str, douban_id: str) -> Optional[Dict[str, Any]]:
        """
        解析电影详情页面

        Args:
            html: HTML内容
            douban_id: 豆瓣ID

        Returns:
            Dict: 电影详情
        """
        soup = BeautifulSoup(html, 'html.parser')

        try:
            movie_detail = {
                "douban_id": douban_id
            }

            # 提取标题
            title_elem = soup.find('span', property='v:itemreviewed')
            movie_detail["title"] = title_elem.text.strip() if title_elem else None

            # 提取原始标题
            original_title_elem = soup.find('span', class_='originalTitle')
            movie_detail["original_title"] = original_title_elem.text.strip() if original_title_elem else None

            # 提取年份
            year_elem = soup.find('span', class_='year')
            if year_elem:
                match = re.search(r'\((\d{4})\)', year_elem.text)
                movie_detail["year"] = int(match.group(1)) if match else None

            # 提取评分
            rating_elem = soup.find('strong', class_='ll rating_num')
            movie_detail["rating"] = float(rating_elem.text.strip()) if rating_elem else None

            # 提取评分人数
            rating_count_elem = soup.find('span', property='v:votes')
            movie_detail["rating_count"] = int(rating_count_elem.text.strip()) if rating_count_elem else None

            # 提取时长
            runtime_elem = soup.find('span', property='v:runtime')
            if runtime_elem:
                match = re.search(r'(\d+)', runtime_elem.text)
                movie_detail["runtime"] = int(match.group(1)) if match else None

            # 提取上映日期
            release_date_elem = soup.find('span', property='v:initialReleaseDate')
            movie_detail["release_date"] = release_date_elem.text.strip() if release_date_elem else None

            # 提取简介
            summary_elem = soup.find('span', property='v:summary')
            movie_detail["overview"] = summary_elem.text.strip() if summary_elem else None

            # 提取导演
            directors = []
            director_elems = soup.find_all('a', rel='v:directedBy')
            for elem in director_elems:
                directors.append(elem.text.strip())
            movie_detail["directors"] = directors

            # 提取演员
            actors = []
            actor_elems = soup.find_all('a', rel='v:starring')
            for elem in actor_elems:
                actors.append(elem.text.strip())
            movie_detail["actors"] = actors

            # 提取类型
            genres = []
            genre_elems = soup.find_all('span', property='v:genre')
            for elem in genre_elems:
                genres.append(elem.text.strip())
            movie_detail["genres"] = genres

            # 提取海报
            poster_elem = soup.find('img', rel='v:image')
            movie_detail["poster_url"] = poster_elem.get('src') if poster_elem else None

            # 提取制片国家
            countries = []
            info_elem = soup.find('div', id='info')
            if info_elem:
                info_text = info_elem.text
                match = re.search(r'制片国家/地区:\s*(.+?)(?=\n|$)', info_text)
                if match:
                    countries = [c.strip() for c in match.group(1).split('/')]
            movie_detail["countries"] = countries

            # 提取语言
            languages = []
            if info_elem:
                info_text = info_elem.text
                match = re.search(r'语言:\s*(.+?)(?=\n|$)', info_text)
                if match:
                    languages = [l.strip() for l in match.group(1).split('/')]
            movie_detail["languages"] = languages

            self.logger.info(f"成功解析电影详情: {movie_detail.get('title')}")

            return movie_detail

        except Exception as e:
            self.logger.error(f"解析电影详情失败: {str(e)}")
            return None

    def _convert_chinese_date(self, date_str: str) -> Optional[str]:
        """
        将中文日期格式转换为标准日期格式

        Args:
            date_str: 中文日期字符串，如"01月31日"、"02月"

        Returns:
            str: 标准日期格式，如"2026-01-31"，如果转换失败返回None
        """
        if not date_str:
            return None

        try:
            # 使用正则表达式匹配中文日期
            # 格式1: "01月31日" -> 2026-01-31
            # 格式2: "02月" -> 2026-02-01
            match = re.search(r'(\d{1,2})月(\d{1,2})日?', date_str.strip())
            if match:
                month = int(match.group(1))
                day = int(match.group(2)) if match.group(2) else 1
                # 使用当前年份
                from datetime import datetime
                year = datetime.now().year
                return f"{year:04d}-{month:02d}-{day:02d}"
        except Exception as e:
            self.logger.warning(f"日期转换失败: {date_str}, 错误: {str(e)}")

        return None

    def clean_text(self, text: str) -> str:
        """清理文本"""
        if not text:
            return ""
        return text.strip().replace('\n', ' ').replace('\r', ' ').replace('\t', ' ')
