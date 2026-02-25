# 豆瓣电影爬虫 - 完整设计方案

## 一、整体架构设计

```
┌─────────────────────────────────────────────────────────────┐
│                    豆瓣电影爬虫系统                          │
├─────────────────────────────────────────────────────────────┤
│                                                              │
│  ┌──────────────┐    ┌──────────────┐    ┌──────────────┐  │
│  │  数据源层    │    │  爬取层      │    │  处理层      │  │
│  │              │    │              │    │              │  │
│  │ • 豆瓣电影   │───▶│ • HTTP请求   │───▶│ • 数据清洗   │  │
│  │ • IMDb电影   │    │ • 页面解析   │    │ • 去重处理   │  │
│  │ • 时光网     │    │ • 反爬处理   │    │ • 格式转换   │  │
│  └──────────────┘    └──────────────┘    └──────────────┘  │
│                                              │               │
│  ┌──────────────┐    ┌──────────────┐       │               │
│  │  存储层      │    │  调度层      │       │               │
│  │              │    │              │       │               │
│  │ • MySQL      │◀───│ • 定时任务   │◀──────┘               │
│  │ • Neo4j      │    │ • 任务队列   │                       │
│  │ • 日志       │    │ • 异常重试   │                       │
│  └──────────────┘    └──────────────┘                       │
│                                                              │
│  ┌──────────────┐    ┌──────────────┐                       │
│  │  接口层      │    │  监控层      │                       │
│  │              │    │              │                       │
│  │ • REST API   │    │ • 爬取统计   │                       │
│  │ • 数据导出   │    │ • 错误日志   │                       │
│  │ • 手动触发   │    │ • 性能监控   │                       │
│  └──────────────┘    └──────────────┘                       │
│                                                              │
└─────────────────────────────────────────────────────────────┘
```

---

## 二、模块设计

### 2.1 核心模块划分

```
crawler/
├── __init__.py
├── config.py              # 配置模块
├── main.py                # 主程序入口
│
├── core/                  # 核心功能模块
│   ├── __init__.py
│   ├── requester.py       # HTTP请求模块
│   ├── parser.py          # 页面解析模块
│   ├── extractor.py       # 数据提取模块
│   └── cleaner.py         # 数据清洗模块
│
├── sources/               # 数据源模块
│   ├── __init__.py
│   ├── base.py            # 基础爬虫类
│   ├── douban.py          # 豆瓣爬虫
│   ├── imdb.py            # IMDb爬虫（预留）
│   └── mtime.py           # 时光网爬虫（预留）
│
├── storage/               # 存储模块
│   ├── __init__.py
│   ├── mysql_store.py     # MySQL存储
│   ├── neo4j_store.py     # Neo4j存储
│   └── file_store.py      # 文件存储
│
├── scheduler/             # 调度模块
│   ├── __init__.py
│   ├── task_scheduler.py  # 任务调度器
│   └── retry_handler.py   # 重试处理器
│
├── utils/                 # 工具模块
│   ├── __init__.py
│   ├── logger.py          # 日志工具
│   ├── user_agent.py      # User-Agent池
│   ├── proxy.py           # 代理池（预留）
│   └── validator.py       # 数据验证工具
│
└── models/                # 数据模型
    ├── __init__.py
    ├── movie.py           # 电影模型
    ├── director.py        # 导演模型
    ├── actor.py           # 演员模型
    └── genre.py           # 类型模型
```

---

## 三、接口设计

### 3.1 爬虫内部接口

#### 3.1.1 数据源接口（BaseCrawler）

```python
class BaseCrawler(ABC):
    """爬虫基类"""

    @abstractmethod
    def fetch_movies(self, category: str, limit: int = 50) -> List[Movie]:
        """爬取电影列表"""
        pass

    @abstractmethod
    def fetch_movie_detail(self, movie_id: str) -> MovieDetail:
        """爬取电影详情"""
        pass

    @abstractmethod
    def parse_movie_list(self, html: str) -> List[Movie]:
        """解析电影列表"""
        pass

    @abstractmethod
    def parse_movie_detail(self, html: str) -> MovieDetail:
        """解析电影详情"""
        pass
```

#### 3.1.2 豆瓣爬虫接口（DoubanCrawler）

```python
class DoubanCrawler(BaseCrawler):
    """豆瓣电影爬虫"""

    # 爬取即将上映的电影
    def fetch_upcoming_movies(self, limit: int = 50) -> List[Movie]:
        pass

    # 爬取正在热映的电影
    def fetch_now_playing_movies(self, limit: int = 50) -> List[Movie]:
        pass

    # 爬取新片榜
    def fetch_new_movies(self, limit: int = 50) -> List[Movie]:
        pass

    # 爬取电影详情
    def fetch_movie_detail(self, douban_id: str) -> MovieDetail:
        pass
```

#### 3.1.3 存储接口（Storage）

```python
class Storage(ABC):
    """存储基类"""

    @abstractmethod
    def save_movie(self, movie: Movie) -> bool:
        """保存电影"""
        pass

    @abstractmethod
    def save_director(self, director: Director) -> bool:
        """保存导演"""
        pass

    @abstractmethod
    def save_actor(self, actor: Actor) -> bool:
        """保存演员"""
        pass

    @abstractmethod
    def save_movie_director(self, movie_id: int, director_id: int) -> bool:
        """保存电影-导演关联"""
        pass

    @abstractmethod
    def save_movie_actor(self, movie_id: int, actor_id: int, character: str) -> bool:
        """保存电影-演员关联"""
        pass

    @abstractmethod
    def check_duplicate(self, title: str) -> bool:
        """检查重复"""
        pass
```

#### 3.1.4 调度接口（Scheduler）

```python
class TaskScheduler:
    """任务调度器"""

    def schedule_daily_crawl(self, time: str = "22:00"):
        """每日定时爬取"""
        pass

    def schedule_interval_crawl(self, hours: int = 12):
        """定时间隔爬取"""
        pass

    def run_once(self):
        """立即执行一次爬取"""
        pass

    def stop(self):
        """停止调度"""
        pass
```

### 3.2 与Spring Boot集成接口

#### 3.2.1 HTTP API接口

```
POST   /api/crawler/start          # 启动爬虫
GET    /api/crawler/status         # 获取爬虫状态
GET    /api/crawler/logs           # 获取爬虫日志
POST   /api/crawler/stop           # 停止爬虫
GET    /api/crawler/stats          # 获取统计信息
```

#### 3.2.2 数据同步接口

```
GET    /api/movies/new             # 获取新爬取的电影
GET    /api/movies/new?days=7      # 获取最近N天爬取的电影
POST   /api/crawler/sync           # 手动触发同步
```

---

## 四、数据模型设计

### 4.1 电影模型（Movie）

```python
@dataclass
class Movie:
    """电影模型"""
    # 基本信息
    title: str                      # 电影标题
    original_title: str = None      # 原始标题
    year: int = None                # 上映年份

    # 评分信息
    rating: float = None            # 豆瓣评分
    rating_count: int = None        # 评分人数

    # 详细信息
    runtime: int = None             # 时长（分钟）
    release_date: str = None        # 上映日期
    overview: str = None            # 简介

    # 元数据
    source: str = "douban"          # 数据来源
    source_id: str = None           # 来源ID（豆瓣ID）
    crawled_at: datetime = None     # 爬取时间

    # 关联数据
    directors: List[str] = None     # 导演列表
    actors: List[str] = None        # 演员列表
    genres: List[str] = None        # 类型列表
```

### 4.2 电影详情模型（MovieDetail）

```python
@dataclass
class MovieDetail(Movie):
    """电影详情模型"""
    # 扩展信息
    poster_url: str = None          # 海报URL
    countries: List[str] = None     # 制片国家
    languages: List[str] = None     # 语言

    # 详细演员信息
    actor_details: List[Actor] = None  # 演员详情列表

    # 详细导演信息
    director_details: List[Director] = None  # 导演详情列表
```

### 4.3 导演模型（Director）

```python
@dataclass
class Director:
    """导演模型"""
    name: str                       # 导演姓名
    source: str = "douban"          # 数据来源
    source_id: str = None           # 来源ID
```

### 4.4 演员模型（Actor）

```python
@dataclass
class Actor:
    """演员模型"""
    name: str                       # 演员姓名
    character_name: str = None      # 角色名称
    source: str = "douban"          # 数据来源
    source_id: str = None           # 来源ID
```

### 4.5 类型模型（Genre）

```python
@dataclass
class Genre:
    """类型模型"""
    name: str                       # 类型名称
```

---

## 五、数据库设计

### 5.1 MySQL表设计

#### 5.1.1 电影表（扩展）

```sql
ALTER TABLE `movie` ADD COLUMN `source` VARCHAR(20) DEFAULT 'test' COMMENT '数据来源';
ALTER TABLE `movie` ADD COLUMN `source_id` VARCHAR(50) COMMENT '来源ID（豆瓣ID等）';
ALTER TABLE `movie` ADD COLUMN `crawled_at` DATETIME COMMENT '爬取时间';
ALTER TABLE `movie` ADD COLUMN `original_title` VARCHAR(255) COMMENT '原始标题';
ALTER TABLE `movie` ADD COLUMN `poster_url` VARCHAR(500) COMMENT '海报URL';

-- 添加索引
CREATE INDEX idx_source ON `movie`(`source`);
CREATE INDEX idx_source_id ON `movie`(`source_id`);
CREATE INDEX idx_crawled_at ON `movie`(`crawled_at`);
```

#### 5.1.2 导演表（扩展）

```sql
ALTER TABLE `director` ADD COLUMN `source` VARCHAR(20) DEFAULT 'test' COMMENT '数据来源';
ALTER TABLE `director` ADD COLUMN `source_id` VARCHAR(50) COMMENT '来源ID';

-- 添加索引
CREATE INDEX idx_director_source ON `director`(`source`);
CREATE INDEX idx_director_source_id ON `director`(`source_id`);
```

#### 5.1.3 演员表（扩展）

```sql
ALTER TABLE `actor` ADD COLUMN `source` VARCHAR(20) DEFAULT 'test' COMMENT '数据来源';
ALTER TABLE `actor` ADD COLUMN `source_id` VARCHAR(50) COMMENT '来源ID';

-- 添加索引
CREATE INDEX idx_actor_source ON `actor`(`source`);
CREATE INDEX idx_actor_source_id ON `actor`(`source_id`);
```

### 5.2 Neo4j节点设计

```cypher
// 电影节点（扩展属性）
CREATE (m:Movie {
    id: 123,
    title: "电影标题",
    source: "douban",
    source_id: "12345678",
    crawled_at: datetime()
})

// 导演节点（扩展属性）
CREATE (d:Director {
    id: 1,
    name: "导演名称",
    source: "douban",
    source_id: "12345"
})

// 演员节点（扩展属性）
CREATE (a:Actor {
    id: 1,
    name: "演员名称",
    source: "douban",
    source_id: "67890"
})
```

---

## 六、爬取策略设计

### 6.1 爬取目标

| 类别 | URL | 说明 |
|------|-----|------|
| 即将上映 | https://movie.douban.com/cinema/later/beijing/ | 豆瓣即将上映电影 |
| 正在热映 | https://movie.douban.com/cinema/nowplaying/ | 豆瓣正在热映电影 |
| 新片榜 | https://movie.douban.com/chart | 豆瓣电影新片榜 |

### 6.2 爬取流程

```
1. 获取电影列表页面
   ↓
2. 解析电影列表（电影标题、豆瓣ID、海报）
   ↓
3. 遍历每个电影，获取电影详情页面
   ↓
4. 解析电影详情（导演、演员、类型、评分、简介）
   ↓
5. 数据清洗（去重、格式统一）
   ↓
6. 检查数据库中是否已存在（通过豆瓣ID）
   ↓
7. 存储到MySQL（电影、导演、演员、关联表）
   ↓
8. 存储到Neo4j（创建节点和关系）
   ↓
9. 记录日志和统计信息
```

### 6.3 反爬策略

```python
# 1. User-Agent轮换
USER_AGENTS = [
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36",
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36",
    # ... 更多User-Agent
]

# 2. 请求延迟
REQUEST_DELAY = 2  # 每次请求间隔2秒
RANDOM_DELAY_RANGE = (1, 3)  # 随机延迟范围

# 3. 请求头伪装
HEADERS = {
    "User-Agent": random_user_agent(),
    "Accept": "text/html,application/xhtml+xml",
    "Accept-Language": "zh-CN,zh;q=0.9",
    "Referer": "https://www.douban.com/"
}

# 4. 异常重试
MAX_RETRY = 3  # 最大重试次数
RETRY_DELAY = 5  # 重试延迟（秒）
```

---

## 七、配置设计

### 7.1 配置文件（config.py）

```python
# 数据库配置
DB_CONFIG = {
    "mysql": {
        "host": "localhost",
        "port": 3306,
        "user": "root",
        "password": "123456",
        "database": "rc_movie"
    },
    "neo4j": {
        "uri": "bolt://localhost:7687",
        "user": "neo4j",
        "password": "123456"
    }
}

# 爬虫配置
CRAWLER_CONFIG = {
    "douban": {
        "base_url": "https://movie.douban.com",
        "upcoming_url": "/cinema/later/beijing/",
        "nowplaying_url": "/cinema/nowplaying/",
        "chart_url": "/chart",
        "request_delay": 2,
        "max_retry": 3
    },
    "schedule": {
        "daily_time": "22:00",  # 每天晚上10点爬取
        "interval_hours": 12    # 或每12小时爬取一次
    }
}

# 日志配置
LOG_CONFIG = {
    "level": "INFO",
    "format": "%(asctime)s - %(name)s - %(levelname)s - %(message)s",
    "file": "../logs/crawler.log"
}
```

---

## 八、监控与日志设计

### 8.1 日志记录

```python
# 日志内容
- 爬取开始时间
- 爬取结束时间
- 爬取电影数量
- 新增电影数量
- 重复电影数量
- 错误信息
- 性能统计
```

### 8.2 统计信息

```python
@dataclass
class CrawlerStats:
    """爬虫统计信息"""
    start_time: datetime
    end_time: datetime = None

    total_movies: int = 0          # 爬取电影总数
    new_movies: int = 0            # 新增电影数
    duplicate_movies: int = 0      # 重复电影数
    failed_movies: int = 0         # 失败电影数

    total_directors: int = 0       # 新增导演数
    total_actors: int = 0          # 新增演员数

    errors: List[str] = None       # 错误列表
```

---

## 九、开发步骤规划

### 阶段1：基础框架（1-2天）
- [ ] 创建项目目录结构
- [ ] 实现配置模块（config.py）
- [ ] 实现日志工具（logger.py）
- [ ] 实现数据模型（models/）

### 阶段2：核心功能（2-3天）
- [ ] 实现HTTP请求模块（requester.py）
- [ ] 实现页面解析模块（parser.py）
- [ ] 实现数据提取模块（extractor.py）
- [ ] 实现数据清洗模块（cleaner.py）

### 阶段3：豆瓣爬虫（2-3天）
- [ ] 实现豆瓣爬虫类（douban.py）
- [ ] 实现电影列表爬取
- [ ] 实现电影详情爬取
- [ ] 实现反爬策略

### 阶段4：存储模块（2天）
- [ ] 实现MySQL存储（mysql_store.py）
- [ ] 实现Neo4j存储（neo4j_store.py）
- [ ] 实现去重逻辑
- [ ] 实现数据库表结构扩展

### 阶段5：调度模块（1-2天）
- [ ] 实现任务调度器（task_scheduler.py）
- [ ] 实现重试处理器（retry_handler.py）
- [ ] 实现定时任务
- [ ] 实现手动触发

### 阶段6：测试与优化（1-2天）
- [ ] 单元测试
- [ ] 集成测试
- [ ] 性能优化
- [ ] 错误处理优化

### 阶段7：Spring Boot集成（1-2天）
- [ ] 实现HTTP API接口
- [ ] 实现数据同步接口
- [ ] 实现状态监控接口
- [ ] 前后端联调

---

**预计总开发时间：10-14天**

---

## 十、配置文件示例

### 10.1 config.py

```python
"""
豆瓣电影爬虫配置文件
"""

# 数据库配置
DB_CONFIG = {
    "mysql": {
        "host": "localhost",
        "port": 3306,
        "user": "root",
        "password": "123456",
        "database": "rc_movie",
        "charset": "utf8mb4"
    },
    "neo4j": {
        "uri": "bolt://localhost:7687",
        "user": "neo4j",
        "password": "123456"
    }
}

# 豆瓣爬虫配置
DOUBAN_CONFIG = {
    "base_url": "https://movie.douban.com",
    "upcoming_url": "/cinema/later/beijing/",
    "nowplaying_url": "/cinema/nowplaying/",
    "chart_url": "/chart",
    "detail_url_template": "/subject/{}/",
    "request_delay": 2,  # 请求延迟（秒）
    "max_retry": 3,      # 最大重试次数
    "timeout": 10        # 请求超时（秒）
}

# User-Agent池
USER_AGENTS = [
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
    "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:121.0) Gecko/20100101 Firefox/121.0",
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.2 Safari/605.1.15"
]

# 调度配置
SCHEDULE_CONFIG = {
    "daily_time": "22:00",  # 每天晚上10点爬取
    "interval_hours": 12    # 或每12小时爬取一次
}

# 日志配置
LOG_CONFIG = {
    "level": "INFO",
    "format": "%(asctime)s - %(name)s - %(levelname)s - %(message)s",
    "file": "../logs/crawler.log",
    "max_bytes": 10 * 1024 * 1024,  # 10MB
    "backup_count": 5
}
```

---

**设计完成！版本：v1.0 | 更新时间：2026-01-30**