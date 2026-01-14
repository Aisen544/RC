# MovieLens 数据集准备说明

## 数据集下载

### MovieLens 100K 数据集

**下载地址**: https://grouplens.org/datasets/movielens/100k/

**官方链接**: http://files.grouplens.org/datasets/movielens/ml-100k.zip

## 文件说明

下载并解压后，将以下文件放置在 `F:\JavaWEB\RC\data\ml-100k\` 目录下：

### 核心数据文件

1. **u.user** - 用户数据
   - 格式：`用户ID | 年龄 | 性别 | 职业 | 邮编`
   - 示例：`1|24|M|technician|85711`
   - 字段说明：
     - 用户ID：唯一标识符
     - 年龄：用户年龄
     - 性别：M（男）/ F（女）
     - 职业：用户职业（如 technician、writer 等）
     - 邮编：邮政编码

2. **u.item** - 电影数据
   - 格式：`电影ID | 标题 | 发行日期 | 视频发行日期 | IMDb URL | 未知 | Action | Adventure | ... | Western`
   - 示例：`1|Toy Story (1995)|01-Jan-1995||https://www.imdb.com/title/tt0114709/|0|0|0|1|1|1|0|0|0|0|0|0|0|0|0|0|0|0|0`
   - 字段说明：
     - 电影ID：唯一标识符
     - 标题：电影名称（包含年份）
     - 发行日期：电影上映日期
     - 视频发行日期：视频发行日期
     - IMDb URL：IMDb 链接
     - 类型字段：从第6个字段开始，每个字段代表一种类型，1表示属于该类型，0表示不属于

3. **u.data** - 评分数据
   - 格式：`用户ID | 电影ID | 评分 | 时间戳`
   - 示例：`196	242	3	881250949`
   - 字段说明：
     - 用户ID：评分用户
     - 电影ID：被评分电影
     - 评分：1-5分（整数）
     - 时间戳：Unix 时间戳

### 其他文件（可选）

- **u.genre** - 类型列表
- **u.occupation** - 职业列表
- **u.info** - 数据集信息
- **u1.base** / **u1.test** - 训练集和测试集
- **ua.base** / **ua.test** - 另一组训练集和测试集
- **ub.base** / **ub.test** - 第三组训练集和测试集

## 数据集统计

- **用户数量**: 943
- **电影数量**: 1682
- **评分数量**: 100,000
- **评分范围**: 1-5
- **稀疏度**: 93.7%

## 电影类型列表

MovieLens 100K 包含以下 19 种类型：

1. Unknown（未知）
2. Action（动作）
3. Adventure（冒险）
4. Animation（动画）
5. Children（儿童）
6. Comedy（喜剧）
7. Crime（犯罪）
8. Documentary（纪录片）
9. Drama（剧情）
10. Fantasy（奇幻）
11. Film-Noir（黑色电影）
12. Horror（恐怖）
13. Musical（音乐）
14. Mystery（悬疑）
15. Romance（爱情）
16. Sci-Fi（科幻）
17. Thriller（惊悚）
18. War（战争）
19. Western（西部）

## 下载步骤

### 方法 1：手动下载

1. 访问 https://grouplens.org/datasets/movielens/100k/
2. 下载 `ml-100k.zip`
3. 解压到 `F:\JavaWEB\RC\data\ml-100k\` 目录

### 方法 2：使用 curl 下载（如果可用）

```bash
# 创建数据目录
mkdir -p F:\JavaWEB\RC\data\ml-100k

# 下载数据集
curl -o F:\JavaWEB\RC\data\ml-100k.zip http://files.grouplens.org/datasets/movielens/ml-100k.zip

# 解压
unzip F:\JavaWEB\RC\data\ml-100k.zip -d F:\JavaWEB\RC\data\
```

### 方法 3：使用 wget 下载（如果可用）

```bash
# 创建数据目录
mkdir -p F:\JavaWEB\RC\data\ml-100k

# 下载数据集
wget -P F:\JavaWEB\RC\data\ http://files.grouplens.org/datasets/movielens/ml-100k.zip

# 解压
unzip F:\JavaWEB\RC\data\ml-100k.zip -d F:\JavaWEB\RC\data\
```

## 数据导入

### 使用 JUnit 测试导入

1. 确保 MySQL 数据库已创建并执行了 `schema.sql`
2. 确保 MovieLens 数据文件已放置在正确位置
3. 运行测试类 `DataImportTest`

```bash
# 运行完整导入
mvn test -Dtest=DataImportTest#testImportAll

# 或分别导入
mvn test -Dtest=DataImportTest#testImportUsers
mvn test -Dtest=DataImportTest#testImportMovies
mvn test -Dtest=DataImportTest#testImportRatings
mvn test -Dtest=DataImportTest#testUpdateMovieRatings
```

### 使用 Spring Boot 应用导入

也可以在应用启动时调用 `DataImporter` 服务进行导入。

## 验证导入结果

导入完成后，可以执行以下 SQL 验证数据：

```sql
-- 查看用户数量
SELECT COUNT(*) FROM user;

-- 查看电影数量
SELECT COUNT(*) FROM movie;

-- 查看评分数量
SELECT COUNT(*) FROM rating;

-- 查看电影类型分布
SELECT g.name, COUNT(mg.movie_id) as count
FROM genre g
LEFT JOIN movie_genre mg ON g.id = mg.genre_id
GROUP BY g.id, g.name
ORDER BY count DESC;

-- 查看评分分布
SELECT rating, COUNT(*) as count
FROM rating
GROUP BY rating
ORDER BY rating;

-- 查看有评分的电影
SELECT m.title, m.rating, m.rating_count
FROM movie m
WHERE m.rating_count > 0
ORDER BY m.rating DESC
LIMIT 10;
```

## 注意事项

1. **文件编码**: MovieLens 数据文件使用 ISO-8859-1 编码，导入时需要注意编码转换
2. **日期格式**: 电影发行日期格式为 `DD-Jan-YYYY`（如 `01-Jan-1995`）
3. **类型字段**: 类型字段从第6个字段开始，共19个字段，每个字段值为 0 或 1
4. **评分范围**: 评分为 1-5 的整数
5. **数据大小**: 解压后约 5MB

## 常见问题

### Q: 下载速度慢怎么办？
A: 可以从镜像站点下载，或者使用国内的数据集镜像。

### Q: 导入失败怎么办？
A: 检查以下几点：
   - MySQL 数据库是否已创建
   - 表结构是否已创建
   - 数据文件路径是否正确
   - 文件编码是否正确

### Q: 导入时间过长？
A: MovieLens 100K 数据集不大，导入应该在几分钟内完成。如果时间过长，可以检查数据库连接配置。

## 参考资料

- [MovieLens 官网](https://grouplens.org/datasets/movielens/)
- [MovieLens 100K 数据集说明](http://files.grouplens.org/datasets/movielens/ml-100k-README.txt)
- [GroupLens Research](https://grouplens.org/)

---

**最后更新时间**: 2026-01-14
**文档版本**: v1.0