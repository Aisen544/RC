# -*- coding: utf-8 -*-
"""
TMDB API 连接测试脚本
用于验证 TMDB API Key 是否有效
"""

import sys
import os

# 添加项目根目录到 Python 路径
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from sources.tmdb import TmdbCrawler
from config import TMDB_CONFIG


def test_tmdb_connection():
    """测试 TMDB API 连接"""
    print("=" * 60)
    print("TMDB API 连接测试")
    print("=" * 60)

    # 检查 API Key
    api_key = TMDB_CONFIG.get("api_key", "")
    if not api_key:
        print("\n❌ TMDB API Key 未配置!")
        print("\n请按以下步骤获取 API Key:")
        print("1. 访问 https://www.themoviedb.org/")
        print("2. 注册/登录账号")
        print("3. 进入 Settings -> API -> Request an API Key")
        print("4. 选择 Developer，填写申请表单")
        print("5. 将获得的 API Key 填入 crawler/config.py 的 TMDB_CONFIG['api_key']")
        return False

    print(f"\n✓ API Key 已配置: {api_key[:8]}...")

    # 初始化爬虫
    crawler = TmdbCrawler(api_key)

    # 测试获取正在上映电影
    print("\n正在测试 API 连接...")
    print("-" * 60)

    try:
        movies = crawler.get_now_playing(page=1)

        if movies:
            print(f"\n✓ API 连接成功!")
            print(f"✓ 获取到 {len(movies)} 部正在上映电影")
            print("\n电影列表 (前5部):")
            for i, movie in enumerate(movies[:5], 1):
                print(f"  {i}. {movie.title} ({movie.year or '未知'}) - 评分: {movie.rating}")
            return True
        else:
            print("\n❌ API 连接失败，请检查 API Key 是否正确")
            return False

    except Exception as e:
        print(f"\n❌ 测试失败: {str(e)}")
        return False


def test_upcoming():
    """测试获取即将上映电影"""
    print("\n" + "=" * 60)
    print("测试获取即将上映电影")
    print("=" * 60)

    api_key = TMDB_CONFIG.get("api_key", "")
    if not api_key:
        print("❌ 请先配置 API Key")
        return False

    crawler = TmdbCrawler(api_key)

    try:
        movies = crawler.get_upcoming(page=1)

        if movies:
            print(f"\n✓ 获取到 {len(movies)} 部即将上映电影")
            print("\n电影列表 (前5部):")
            for i, movie in enumerate(movies[:5], 1):
                print(f"  {i}. {movie.title} ({movie.year or '未知'}) - 上映日期: {movie.release_date}")
            return True
        else:
            print("\n❌ 获取失败")
            return False

    except Exception as e:
        print(f"\n❌ 测试失败: {str(e)}")
        return False


if __name__ == "__main__":
    print("\nTMDB API 测试工具")
    print("用于验证 TMDB API Key 配置是否正确\n")

    success = test_tmdb_connection()

    if success:
        test_upcoming()

    print("\n" + "=" * 60)
    if success:
        print("测试完成! TMDB API 可用")
    else:
        print("测试失败，请检查配置")
    print("=" * 60)
