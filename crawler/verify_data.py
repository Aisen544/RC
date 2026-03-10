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

# 查询爬虫写入的电影
cursor.execute("""
    SELECT id, title, release_date, source, imported_at 
    FROM movie 
    WHERE source = 'crawler' 
    ORDER BY id DESC 
    LIMIT 10
""")

print("=" * 80)
print("最新爬取的电影数据 (source = 'crawler')")
print("=" * 80)
print(f"{'ID':<6} {'Title':<30} {'Release':<12} {'Source':<10} {'Imported'}")
print("-" * 80)

for row in cursor.fetchall():
    print(f"{row[0]:<6} {row[1][:28]:<30} {str(row[2]):<12} {row[3]:<10} {row[4]}")

# 统计
cursor.execute("SELECT COUNT(*) FROM movie WHERE source = 'crawler'")
count = cursor.fetchone()[0]
print("-" * 80)
print(f"总计: {count} 部爬虫电影")

conn.close()
