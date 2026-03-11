# -*- coding: utf-8 -*-
import pymysql

conn = pymysql.connect(
    host='localhost', 
    port=3306, 
    user='root', 
    password='123456', 
    database='rc_movie', 
    charset='utf8mb4'
)

cursor = conn.cursor()

# 检查重复电影
cursor.execute("""
    SELECT title, COUNT(*) as cnt 
    FROM movie 
    WHERE source = 'crawler' 
    GROUP BY title 
    HAVING cnt > 1
""")
rows = cursor.fetchall()

print(f"重复电影数量: {len(rows)}")
if rows:
    print("\n重复电影列表:")
    for r in rows[:10]:
        print(f"  {r[0]}: {r[1]}次")

# 统计总数
cursor.execute("SELECT COUNT(*) FROM movie WHERE source = 'crawler'")
total = cursor.fetchone()[0]
print(f"\n爬虫电影总数: {total}")

conn.close()