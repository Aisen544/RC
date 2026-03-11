# 豆瓣电影爬虫 - 问题记录与解决方案

## 项目信息
- **项目名称**: 智能电影推荐系统 - 豆瓣电影爬虫
- **开发时间**: 2026-01-30
- **Python版本**: 3.6.1
- **状态**: 开发中

---

## 已解决问题 ✅

### 问题1: BeautifulSoup 4.13.0 不兼容 Python 3.6

**问题描述**:
```
SyntaxError: future feature annotations is not defined
```

**原因**: BeautifulSoup 4.13.0 使用了 Python 3.7+ 的特性，不兼容 Python 3.6

**解决路径**:
1. 检查Python版本: `venv\Scripts\python.exe --version` → 3.6.1
2. 降级BeautifulSoup版本
3. 安装兼容版本

**解决方法**:
```bash
venv\Scripts\pip.exe install beautifulsoup4==4.9.3
```

**验证**:
```bash
venv\Scripts\pip.exe list | findstr beautifulsoup4
# 输出: beautifulsoup4 (4.9.3)
```

**状态**: ✅ 已解决

---

### 问题2: Brotli 压缩导致响应内容乱码

**问题描述**:
- 豆瓣返回的HTML内容是乱码
- 响应长度正常但无法解析
- Content-Encoding: br (Brotli压缩)

**原因**: 
- 豆瓣使用 Brotli 压缩（不是 gzip）
- Python requests 库需要 brotli 库支持
- 没有安装 brotli 导致无法解压

**解决路径**:
1. 检查响应头: Content-Encoding: br
2. 检查是否安装 brotli 库
3. 安装 brotli 库
4. 修改 requester.py 添加编码设置

**解决方法**:
```bash
# 安装 brotli 库
venv\Scripts\pip.exe install brotli

# 修改 requester.py
response.encoding = response.apparent_encoding
```

**验证**:
```bash
# 测试响应内容
python test_douban.py
# 输出: Content-Encoding: br
# 输出: 响应长度: 101008 (从12KB增加到101KB)
# 输出: 响应内容包含HTML标签
```

**状态**: ✅ 已解决

---

### 问题3: 豆瓣页面HTML结构解析失败

**问题描述**:
- 成功获取HTML内容但解析结果为0部电影
- 解析器查找 `class="list-item"` 但豆瓣使用 `class="item"`

**原因**: 
- 豆瓣即将上映页面的HTML结构变化
- 原解析器使用的选择器不匹配实际HTML结构

**解决路径**:
1. 测试不同的CSS选择器
2. 查看实际HTML结构
3. 找到正确的选择器: `class="item"`
4. 修改解析器适配实际结构

**实际HTML结构**:
```html
<div class="item mod">
  <a class="thumb" href="https://movie.douban.com/subject/37296908/">
    <img class="" src="https://img3.doubanio.com/view/photo/s_ratio_poster/public/p2928951663.webp"/>
  </a>
  <div class="intro">
    <h3>
      <a class="" href="https://movie.douban.com/subject/37296908/">非传统浪漫关系</a>
      <span class="icon"></span>
    </h3>
    <ul>
      <li class="dt">01月31日</li>
      <li class="dt">剧情 / 喜剧 / 爱情</li>
      <li class="dt">中国大陆</li>
      <li class="dt last"><span class="">4441人想看</span></li>
    </ul>
  </div>
</div>
```

**解决方法**:
```python
# 修改 parser.py
# 原选择器
items = soup.find_all('div', class_='list-item')

# 修改为
items = soup.find_all('div', class_='item')

# 修改标题提取逻辑
title = None
intro_div = item.find('div', class_='intro')
if intro_div:
    h3_elem = intro_div.find('h3')
    if h3_elem:
        title_link = h3_elem.find('a')
        if title_link:
            title = title_link.text.strip()

# 修改类型提取逻辑
dt_elements = item.find_all('li', class_='dt')
genres = []
if len(dt_elements) >= 2:
    genre_text = dt_elements[1].text.strip()
    if '/' in genre_text:
        genres = [g.strip() for g in genre_text.split('/') if g.strip()]
```

**验证**:
```bash
python test_parse_detail.py
# 输出: 成功解析 21 部电影
# 输出: 电影 1: {'title': '非传统浪漫关系', 'douban_id': '37296908', ...}
```

**状态**: ✅ 已解决

---

### 问题4: MySQL数据库字段缺失

**问题描述**:
```
(1054, "Unknown column 'source_id' in 'where clause'")
(1054, "Unknown column 'original_title' in 'field list'")
(1054, "Unknown column 'crawled_at' in 'field list'")
```

**原因**: 
- 爬虫需要额外的字段来存储爬虫数据
- 原数据库表结构缺少这些字段

**解决路径**:
1. 查看当前表结构
2. 识别缺失的字段
3. 添加缺失的字段

**解决方法**:
```sql
-- 添加 source_id 字段
ALTER TABLE movie ADD COLUMN source_id VARCHAR(50) COMMENT '来源ID（豆瓣ID等）';

-- 添加 original_title 字段
ALTER TABLE movie ADD COLUMN original_title VARCHAR(255) COMMENT '原始标题';

-- 添加 crawled_at 字段
ALTER TABLE movie ADD COLUMN crawled_at DATETIME COMMENT '爬取时间';

-- 注意: source 和 poster_url 字段已存在，无需添加
```

**验证**:
```bash
mysql -u root -p123456 rc_movie -e "DESCRIBE movie;"
# 输出应包含: source, source_id, original_title, poster_url, crawled_at
```

**状态**: ✅ 已解决

---

### 问题6: 日期格式转换失败

**问题描述**:
```
(1292, "Incorrect date value: '01月31日' for column 'release_date' at row 1")
```

**现象**:
- 豆瓣返回的日期格式为中文格式（如"01月31日"、"02月07日"）
- MySQL的DATE字段需要标准格式（如"2026-01-31"）
- 导致所有电影保存失败

**原因**:
- 豆瓣列表页使用中文日期格式
- MySQL DATE类型不接受中文格式
- 缺少日期格式转换逻辑

**解决方法**:
```python
# 在 parser.py 中添加日期转换方法

def _convert_chinese_date(self, date_str: str) -> Optional[str]:
    """将中文日期格式转换为标准日期格式"""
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

# 在 _parse_list_item 方法中使用
date_elem = item.find('li', class_='dt')
release_date_raw = date_elem.text.strip() if date_elem else None
release_date = self._convert_chinese_date(release_date_raw)
```

**验证**:
```bash
python main.py
# 输出: 新增电影数: 21
# 输出: 失败电影数: 0
# 输出: 成功保存电影: 非传统浪漫关系, ID: 1753
```

**状态**: ✅ 已解决

---

### 问题7: 类型表字段缺失

**问题描述**:
```
(1054, "Unknown column 'created_at' in 'field list'")
```

**现象**:
- 类型关联保存失败
- MySQL错误提示缺少 created_at 字段
- 但电影保存成功

**原因**:
- `genre` 表只有 `id`、`name`、`description` 字段
- `mysql_store.py` 的 `_get_or_create_genre` 方法尝试插入 `created_at` 和 `updated_at` 字段
- 数据库表结构与代码不匹配

**数据库表结构**:
```sql
CREATE TABLE IF NOT EXISTS `genre` (
  `id` INT PRIMARY KEY AUTO_INCREMENT COMMENT '类型ID',
  `name` VARCHAR(50) NOT NULL UNIQUE COMMENT '类型名称',
  `description` VARCHAR(255) COMMENT '类型描述'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='电影类型表';
```

**解决方法**:
```python
# 修改 mysql_store.py 的 _get_or_create_genre 方法

def _get_or_create_genre(self, genre_name: str) -> Optional[int]:
    """获取或创建类型"""
    try:
        with self.connection.cursor() as cursor:
            # 先检查是否已存在
            check_sql = "SELECT id FROM genre WHERE name = %s"
            cursor.execute(check_sql, (genre_name,))
            result = cursor.fetchone()
            if result:
                return result["id"]

            # 不存在则插入（genre表只有name和description字段）
            sql = "INSERT INTO genre (name, description) VALUES (%s, %s)"
            cursor.execute(sql, (genre_name, genre_name))
            self.connection.commit()
            return cursor.lastrowid
    except Exception as e:
        self.logger.error(f"获取或创建类型失败: {str(e)}")
        return None
```

**验证**:
```bash
python main.py
# 输出: 成功保存电影: 非传统浪漫关系
# 输出: 无类型关联错误
```

**状态**: ✅ 已解决

---

## 未解决问题 ⚠️

### 问题5: 电影详情页JavaScript PoW验证

**问题描述**:
```
豆瓣详情页返回JavaScript验证页面，不是电影数据
```

**现象**:
- 成功获取电影列表（21部电影）
- 获取电影详情页面时返回JavaScript PoW验证页面
- 无法解析电影详情数据

**原因**:
- 豆瓣详情页使用JavaScript工作量证明（PoW）验证
- 强反爬虫机制，需要JavaScript计算才能访问详情页
- 验证页面包含 SHA-512 计算

**实际返回内容**:
```html
<script>
async function process(data, difficulty = 4) {
    // SHA-512 PoW challenge
}
</script>
```

**解决方案（采用方案1）**:
- **方案1**: 只使用列表页数据 ✅ 已采用
- **方案2**: 使用Selenium模拟浏览器
- **方案3**: 添加Cookie和延迟

**实施方法**:
```python
# 修改 douban.py 的 crawl_movies_with_details 方法
# 跳过详情页爬取，直接使用列表数据构建 MovieDetail 对象

def crawl_movies_with_details(self, category: str = "upcoming", limit: int = 50):
    # 爬取电影列表
    movies = self.fetch_upcoming_movies(limit)

    # 直接使用列表数据构建 MovieDetail 对象
    movie_details = []
    for movie in movies:
        movie_detail = MovieDetail(
            title=movie.title,
            original_title=movie.title,
            year=None,  # 列表页没有年份
            rating=movie.rating,
            rating_count=None,  # 列表页没有评分人数
            runtime=None,  # 列表页没有时长
            release_date=movie.release_date,
            overview=None,  # 列表页没有简介
            source=movie.source,
            source_id=movie.source_id,
            crawled_at=movie.crawled_at,
            directors=None,  # 列表页没有导演
            actors=None,  # 列表页没有演员
            genres=movie.genres,  # 列表页有类型
            poster_url=None,  # 列表页没有海报
            countries=None,  # 列表页没有国家
            languages=None,  # 列表页没有语言
            actor_details=[],
            director_details=[]
        )
        movie_details.append(movie_detail)
    return movie_details
```

**验证**:
```bash
python main.py
# 输出: 成功爬取 21 部电影（仅列表页数据）
# 输出: 新增电影数: 21
# 输出: 失败电影数: 0
```

**状态**: ✅ 已解决（采用方案1）

---

### 问题6: Neo4j数据库连接失败

**问题描述**:
```
{code: Neo.ClientError.Security.Unauthorized} 
{message: The client is unauthorized due to authentication failure.}
```

**现象**:
- Neo4j连接失败
- 爬降级为只使用MySQL存储
- 无法构建知识图谱

**原因**: 
- Neo4j密码配置不正确
- config.py 中的密码与实际Neo4j密码不匹配

**解决路径**:
1. 确认Neo4j是否正在运行
2. 尝试多个可能的密码
3. 修改 config.py 中的密码配置

**解决方法**:
```python
# 修改 config.py 中的Neo4j配置
DB_CONFIG = {
    "neo4j": {
        "uri": "bolt://localhost:7687",
        "user": "neo4j",
        "password": "anq35426"  # 正确密码
    }
}
```

**尝试的密码**:
1. `Anq35426` - ❌ 失败
2. `Anq@35426` - ❌ 失败
3. `anq35426` - ✅ 成功

**验证**:
```bash
python test_neo4j.py
# 输出: Neo4j连接成功！测试查询结果: 1
# 输出: Neo4j Kernel: ['2025.10.1'] enterprise
# 输出: Cypher: ['5', '25']
```

**状态**: ✅ 已解决

---

### 问题7: 豆瓣429错误（请求过于频繁）

**问题描述**:
```
requester - WARNING: 请求失败，状态码: 429, URL: https://movie.douban.com/subject/37395676/
```

**现象**:
- 爬取电影详情时频繁遇到429错误
- 请求过于频繁被豆瓣限制
- 导致部分电影详情获取失败

**原因**: 
- 豆瓣反爬虫机制
- 请求间隔太短
- 同一IP请求过于频繁

**影响**:
- 21部电影中，17部成功，4部失败
- 失败率约19%

**临时解决方案**:
- 已实现重试机制（最多重试3次）
- 重试间隔递增（1秒、2秒、4秒）

**长期解决方案**:
1. 增加请求延迟（当前2秒，建议5-10秒）
2. 使用代理IP池
3. 添加随机延迟
4. 降低并发数
5. 使用Cookie登录

**待优化**: 需要调整请求策略

**状态**: ⚠️ 部分解决（有重试机制但成功率不高）

---

## 技术债务

### 1. Python版本过低
- **问题**: Python 3.6.1 较旧，许多新库不支持
- **影响**: 无法使用最新版本的依赖库
- **已受影响**: cryptography 只能使用 3.4.8 版本，无法使用最新版
- **建议**: 升级到 Python 3.8+

### 2. 依赖版本管理
- **问题**: 手动降级BeautifulSoup和cryptography，依赖版本混乱
- **当前版本**:
  - beautifulsoup4: 4.9.3
  - cryptography: 3.4.8
  - pip: 21.3.1
- **影响**: 维护困难，可能有兼容性问题
- **建议**: 使用 requirements.txt 管理依赖

### 3. 错误处理不完善
- **问题**: 详情解析失败时没有详细的错误信息
- **影响**: 难以调试问题
- **建议**: 添加更详细的日志和异常处理

### 3. 错误处理不完善
- **问题**: 详情解析失败时没有详细的错误信息
- **影响**: 难以调试问题
- **建议**: 添加更详细的日志和异常处理

---

## 性能问题

### 1. 爬取速度慢
- **问题**: 爬取17部电影耗时约2分钟
- **原因**: 请求延迟2秒 + 429错误重试
- **优化方向**: 
  - 并发爬取（需注意反爬）
  - 减少详情页爬取（只爬取必要信息）

### 2. 内存占用
- **问题**: 大量电影数据可能占用较多内存
- **优化方向**: 
  - 分批处理
  - 及时释放资源

---

---

### 问题8: MySQL连接失败（缺少cryptography库）

**问题描述**:
```
RuntimeError: 'cryptography' package is required for sha256_password or caching_sha2_password auth methods
```

**现象**:
- 运行 `test_neo4j.py`、`test_douban.py`、`test_parse_detail.py` 都能通过
- 但运行 `main.py` 时失败，提示 MySQL 连接失败
- 错误提示缺少 cryptography 包

**原因**:
- MySQL 8.0 使用新的认证方式：`caching_sha2_password`
- PyMySQL 需要 `cryptography` 库来支持这种认证方式
- 测试程序不涉及 MySQL 连接，所以能通过
- 主程序需要连接 MySQL，所以失败

**解决路径**:
1. 尝试安装 cryptography 库
2. pip 版本太旧（9.0.1），导致安装失败
3. 升级 pip 到 21.3.1
4. 安装 cryptography 40.0.2 版本（太新，不兼容 Python 3.6.1）
5. 降级到 cryptography 3.4.8 版本（兼容 Python 3.6.1）

**解决方法**:
```bash
# 1. 升级 pip
venv\Scripts\python.exe -m pip install --upgrade pip

# 2. 安装兼容 Python 3.6 的 cryptography 版本
venv\Scripts\pip.exe install cryptography==3.4.8

# 验证安装
venv\Scripts\pip.exe list | findstr cryptography
# 输出: cryptography (3.4.8)
```

**关键点**:
- Python 3.6.1 不支持 cryptography 40.0.2（需要 Python 3.7+）
- cryptography 3.4.8 是最后一个支持 Python 3.6 的稳定版本

**验证**:
```bash
python main.py
# 输出: MySQL数据库连接成功
# 输出: Neo4j数据库连接成功
# 输出: 爬取电影总数: 21
# 输出: 新增电影数: 0（已存在）
# 输出: 重复电影数: 21
```

**状态**: ✅ 已解决

---

## 总结

### 已解决问题: 9个 ✅
1. BeautifulSoup版本兼容性（4.13.0 → 4.9.3）
2. Brotli压缩解压（安装 brotli 库）
3. 豆瓣HTML结构解析（class="list-item" → class="item"）
4. MySQL字段缺失（添加 source_id, original_title, crawled_at）
5. Neo4j数据库连接（密码：anq35426）
6. 电影详情页JavaScript PoW验证（采用方案1：只使用列表页数据）
7. 日期格式转换（中文 → 标准格式）
8. 类型表字段缺失（修正 SQL 插入语句）
9. MySQL连接失败（安装 cryptography==3.4.8）

### 未解决问题: 1个 ⚠️
1. 豆瓣429错误（部分解决，有重试机制但成功率约81%）

### 核心功能状态
- ✅ 电影列表爬取: 成功（21/21）
- ✅ 电影数据保存: 成功（MySQL + Neo4j双存储）
- ✅ 日期格式转换: 成功
- ✅ 类型关联: 成功
- ✅ MySQL存储: 正常工作
- ✅ Neo4j存储: 正常工作

### 下一步优先级
1. **高优先级**: 优化请求策略减少429错误（增加延迟、使用代理）
2. **中优先级**: 添加定时任务调度（APScheduler）
3. **低优先级**: 前端界面开发（Vue 3 + Element Plus）

---

### 问题9: Maven 编译失败（executable 路径错误）

**问题描述**:
```
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.11.0:compile
Compilation failure
```

**现象**:
- Maven 编译时报 "Compilation failure" 但没有详细错误信息
- 有时编译成功，有时失败，不稳定

**原因**:
- `pom.xml` 中的 `maven-compiler-plugin` 配置了 `executable` 参数
- 路径配置错误：指向目录而非 javac.exe 文件
- 错误配置：`C:\Users\Aisen\.jdks\corretto-17.0.12`
- 正确配置：`C:\Users\Aisen\.jdks\corretto-17.0.12\bin\javac.exe`

**解决方法**:
```xml
<!-- 修改 pom.xml -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.11.0</version>
    <configuration>
        <source>17</source>
        <target>17</target>
        <encoding>UTF-8</encoding>
        <executable>C:\Users\Aisen\.jdks\corretto-17.0.12\bin\javac.exe</executable>
        <fork>true</fork>
    </configuration>
</plugin>
```

**验证**:
```bash
mvn clean compile -DskipTests
# 输出: BUILD SUCCESS
```

**状态**: ✅ 已解决

---

### 问题10: 数据库字段不匹配（关联表 created_at 字段）

**问题描述**:
```
(1054, "Unknown column 'created_at' in 'field list'")
```

**现象**:
- 保存电影-类型关联失败
- 保存电影-导演关联失败
- 保存电影-演员关联失败
- 但电影主数据保存成功

**原因**:
- 爬虫代码使用 `created_at` 字段
- 数据库 `movie_genre`、`movie_director`、`movie_actor` 表没有 `created_at` 字段
- 代码与数据库表结构不一致

**数据库表结构**:
```sql
-- movie_genre 表只有 movie_id 和 genre_id
CREATE TABLE IF NOT EXISTS `movie_genre` (
  `movie_id` INT NOT NULL,
  `genre_id` INT NOT NULL,
  PRIMARY KEY (`movie_id`, `genre_id`)
);

-- movie_director 表只有 movie_id, director_id, order
CREATE TABLE IF NOT EXISTS `movie_director` (
  `movie_id` INT NOT NULL,
  `director_id` INT NOT NULL,
  `order` INT DEFAULT 0,
  PRIMARY KEY (`movie_id`, `director_id`)
);

-- movie_actor 表只有 movie_id, actor_id, character_name, order
CREATE TABLE IF NOT EXISTS `movie_actor` (
  `movie_id` INT NOT NULL,
  `actor_id` INT NOT NULL,
  `character_name` VARCHAR(100),
  `order` INT DEFAULT 0,
  PRIMARY KEY (`movie_id`, `actor_id`)
);
```

**解决方法**:
```python
# 修改 mysql_store.py

# save_movie_director 方法
sql = "INSERT INTO movie_director (movie_id, director_id, `order`) VALUES (%s, %s, %s)"

# save_movie_actor 方法
sql = "INSERT INTO movie_actor (movie_id, actor_id, character_name, `order`) VALUES (%s, %s, %s, %s)"

# save_movie_genre 方法
sql = "INSERT INTO movie_genre (movie_id, genre_id) VALUES (%s, %s)"

# save_director 方法（director 表没有 source, source_id, created_at, updated_at）
sql = "INSERT INTO director (name) VALUES (%s)"

# save_actor 方法（actor 表没有 source, source_id, created_at, updated_at）
sql = "INSERT INTO actor (name) VALUES (%s)"
```

**验证**:
```bash
python main.py
# 输出: 成功保存电影详情: 呼啸山庄
# 输出: 无 ERROR 日志
```

**状态**: ✅ 已解决

---

### 问题11: 电影重复爬取

**问题描述**:
- 每次运行爬虫都会插入重复电影
- 数据库中同一部电影有多条记录

**原因**:
- 原去重逻辑使用 `source_id` 字段
- 数据库没有 `source_id` 字段
- 导致去重查询永远返回空，每次都插入新记录

**解决方法**:
```python
# 修改 mysql_store.py，新增方法
def get_movie_id_by_title_and_year(self, title: str, release_date: str = None) -> Optional[int]:
    """通过标题和上映年份获取电影ID（用于去重）"""
    try:
        with self.connection.cursor() as cursor:
            if release_date and len(release_date) >= 4:
                year = release_date[:4]
                sql = "SELECT id FROM movie WHERE title = %s AND YEAR(release_date) = %s"
                cursor.execute(sql, (title, year))
            else:
                sql = "SELECT id FROM movie WHERE title = %s LIMIT 1"
                cursor.execute(sql, (title,))
            
            result = cursor.fetchone()
            if result:
                return result["id"]
            return None
    except Exception as e:
        self.logger.error(f"通过标题查找电影ID失败: {str(e)}")
        return None

# 修改 save_movie_detail 方法
existing_movie_id = self.get_movie_id_by_title_and_year(
    movie_detail.title, 
    movie_detail.release_date
)

if existing_movie_id:
    # 更新现有记录
    self.logger.info(f"电影已存在（标题+年份匹配），执行更新: {movie_detail.title}")
else:
    # 插入新记录
    self.logger.info(f"新电影，执行插入: {movie_detail.title}")
```

**验证**:
```bash
python main.py
# 输出: 电影已存在（标题+年份匹配），执行更新: 呼啸山庄
# 输出: 电影已存在（标题+年份匹配），执行更新: 神头岭1938
# ...
# 输出: 爬虫执行完成
```

**状态**: ✅ 已解决

---

### 问题12: Python 控制台中文乱码

**问题描述**:
- Windows 控制台输出中文时显示乱码
- 日志文件正常，但控制台显示异常

**原因**:
- Windows 控制台默认使用 GBK 编码
- Python 输出 UTF-8 编码
- 编码不匹配导致乱码

**解决方法**:
```python
# 在 main.py 开头添加
import sys
import io

# 设置控制台编码为 UTF-8
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')
```

**状态**: ✅ 已解决

---

### 问题13: Java 版本不匹配

**问题描述**:
```
java.lang.ClassNotFoundException: com.lv.rc.RcApplication
```

**现象**:
- 项目需要 Java 17
- 系统 PATH 指向 Java 8
- 导致运行时找不到类

**原因**:
- 系统环境变量 JAVA_HOME 指向 Java 8
- 项目使用 Java 17 特性
- 版本不兼容

**解决方法**:
在 IDEA 中配置正确的 JDK：
1. File → Project Structure → Project → SDK: 选择 Java 17
2. File → Settings → Build → Compiler → Java Compiler → Project bytecode version: 17
3. File → Settings → Build Tools → Maven → Runner → JRE: 选择 Java 17

**状态**: ✅ 已解决

---

## 总结

### 已解决问题: 13个 ✅
1. BeautifulSoup版本兼容性（4.13.0 → 4.9.3）
2. Brotli压缩解压（安装 brotli 库）
3. 豆瓣HTML结构解析（class="list-item" → class="item"）
4. MySQL字段缺失（添加 source_id, original_title, crawled_at）
5. Neo4j数据库连接（密码：anq35426）
6. 电影详情页JavaScript PoW验证（采用方案1：只使用列表页数据）
7. 日期格式转换（中文 → 标准格式）
8. 类型表字段缺失（修正 SQL 插入语句）
9. MySQL连接失败（安装 cryptography==3.4.8）
10. Maven编译失败（修正 executable 路径）
11. 数据库字段不匹配（去掉 created_at 等字段）
12. 电影重复爬取（标题+年份去重）
13. Python控制台乱码（设置 UTF-8 编码）

### 核心功能状态
- ✅ 电影列表爬取: 成功（21/21）
- ✅ 电影数据保存: 成功（MySQL + Neo4j双存储）
- ✅ 去重机制: 成功（标题+年份）
- ✅ 类型关联: 成功
- ✅ MySQL存储: 正常工作
- ✅ Neo4j存储: 正常工作
- ✅ TMDB备用数据源: 已集成

---

**文档创建时间**: 2026-01-30
**最后更新时间**: 2026-03-11
**文档版本**: v3.0