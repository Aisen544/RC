# -*- coding: utf-8 -*-
"""清理重复电影数据，只保留最新的一条"""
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

# 找出重复电影，保留 id 最大的那条
cursor.execute("""
    SELECT title, MAX(id) as keep_id, COUNT(*) as cnt
    FROM movie 
    WHERE source = 'crawler' 
    GROUP BY title 
    HAVING cnt > 1
""")
duplicates = cursor.fetchall()

print(f"发现 {len(duplicates)} 部重复电影")

deleted_count = 0
for title, keep_id, cnt in duplicates:
    # 删除其他重复记录
    cursor.execute("""
        DELETE FROM movie 
        WHERE title = %s AND source = 'crawler' AND id != %s
    """, (title, keep_id))
    deleted_count += cursor.rowcount
    print(f"  {title}: 保留 ID {keep_id}，删除 {cnt-1} 条")

conn.commit()

# 验证
cursor.execute("SELECT COUNT(*) FROM movie WHERE source = 'crawler'")
total = cursor.fetchone()[0]
print(f"\n清理完成！删除 {deleted_count} 条重复记录")
print(f"剩余爬虫电影: {total} 部")

conn.close()