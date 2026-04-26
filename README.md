# 智能电影推荐系统

## 项目简介

一个结合协同过滤算法、知识图谱和实时新片爬取的智能电影推荐系统。

## 核心特性

- **协同过滤推荐**：实现 **Item-based CF**（物品相似度矩阵 + 余弦相似度）；**User-based CF** 保留独立接口，混合推荐中未参与融合
- **知识图谱增强**：在 MySQL 中维护导演/演员/类型关联，在线推荐按关系加权扩展候选；Neo4j 用于图数据导入与统计，与关系库双存储
- **实时新片推荐**：爬取豆瓣等新片入库，按近时间窗口与用户偏好匹配
- **混合推荐策略**：**ItemCF + 知识图谱式推荐 + 新片推荐** 三路融合（默认权重见 `application.yml` 中 `rc.recommendation.*.weight`）
- **管理后台（Vue + Spring Security JWT）**：管理员登录后使用 `adminToken` 调用 `/api/admin/**`；支持用户管理、类型/导演/演员/评分/收藏 CRUD、评论列表与软删、**影片管理端分页列表与创建/更新/删除**（`AdminMovieController`）；Swagger 支持 Bearer 鉴权

## 技术栈

### 后端
- **框架**：Spring Boot 2.7.18
- **语言**：Java 17
- **数据库**：MySQL 8.0, Neo4j 4.4, Redis 6.x
- **ORM**：MyBatis, Spring Data Neo4j
- **推荐算法**：自研 **ItemSimilarityMatrixService**（全量评分构建物品相似度，Caffeine 缓存）；`pom.xml` 中保留 Apache Mahout 等依赖，主路径未调用 Mahout API

### 前端
- **框架**：Vue 3
- **UI组件**：Element Plus
- **HTTP客户端**：Axios

### 爬虫
- **语言**：Python 3.8+
- **工具**：Selenium, BeautifulSoup, Requests
- **调度**：Python 侧可用 APScheduler；新片同步亦可由后端 **Spring `@Scheduled`** 触发（见 `rc.recommendation.new-movie.cron`）

## 项目结构

```
F:\JavaWEB\RC\
├───src\
│   ├───main\
│   │   ├───java\
│   │   │   └───com\
│   │   │       └───lv\
│   │   │           └───rc\
│   │   │               ├───RcApplication.java          # Spring Boot 主应用类
│   │   │               ├───algorithm\                  # 推荐算法
│   │   │               │   ├───ItemBasedCF.java        # 基于物品的协同过滤
│   │   │               │   ├───UserBasedCF.java        # 基于用户的协同过滤
│   │   │               │   └───KnowledgeGraphRecommendation.java  # 知识图谱推荐
│   │   │               ├───config\                     # 配置类
│   │   │               │   ├───SecurityConfig.java     # Spring Security 配置
│   │   │               │   └───SwaggerConfig.java      # Swagger API 文档配置
│   │   │               ├───controller\                 # 控制器层
│   │   │               │   ├───HealthController.java   # 健康检查
│   │   │               │   ├───MovieController.java    # 电影相关接口
│   │   │               │   ├───RatingController.java   # 评分相关接口
│   │   │               │   ├───RecommendationController.java  # 推荐算法接口
│   │   │               │   ├───UserController.java     # 用户相关接口
│   │   │               │   └───GraphController.java     # 知识图谱接口
│   │   │               ├───dto\                        # 数据传输对象
│   │   │               │   └───Result.java              # 统一响应格式
│   │   │               ├───entity\                     # 实体类
│   │   │               │   ├───User.java
│   │   │               │   ├───Movie.java
│   │   │               │   ├───Rating.java
│   │   │               │   ├───Genre.java
│   │   │               │   ├───Director.java
│   │   │               │   └───Actor.java
│   │   │               ├───exception\                  # 异常处理
│   │   │               │   └───GlobalExceptionHandler.java
│   │   │               ├───mapper\                     # MyBatis Mapper
│   │   │               │   ├───UserMapper.java
│   │   │               │   ├───MovieMapper.java
│   │   │               │   ├───RatingMapper.java
│   │   │               │   ├───GenreMapper.java
│   │   │               │   ├───DirectorMapper.java
│   │   │               │   └───ActorMapper.java
│   │   │               ├───neo4j\                      # Neo4j 节点类
│   │   │               │   ├───ActorNode.java
│   │   │               │   ├───DirectorNode.java
│   │   │               │   ├───GenreNode.java
│   │   │               │   ├───MovieNode.java
│   │   │               │   └───UserNode.java
│   │   │               ├───repository\                 # Neo4j Repository
│   │   │               │   └───MovieRepository.java
│   │   │               ├───service\                    # 服务层
│   │   │               │   ├───UserService.java
│   │   │               │   ├───MovieService.java
│   │   │               │   ├───RatingService.java
│   │   │               │   ├───RecommendationService.java
│   │   │               │   ├───GenreService.java
│   │   │               │   ├───DirectorService.java
│   │   │               │   ├───ActorService.java
│   │   │               │   └───impl\                     # 服务实现
│   │   │               │       ├───UserServiceImpl.java
│   │   │               │       ├───MovieServiceImpl.java
│   │   │               │       ├───RatingServiceImpl.java
│   │   │               │       ├───RecommendationServiceImpl.java
│   │   │               │       ├───GenreServiceImpl.java
│   │   │               │       ├───DirectorServiceImpl.java
│   │   │               │       └───ActorServiceImpl.java
│   │   │               └───util\                       # 工具类
│   │   │                   ├───DataImporter.java         # 数据导入工具
│   │   │                   └───MockDataGenerator.java    # 模拟数据生成器
│   │   └───resources\
│   │       ├───application.yml           # 应用配置文件
│   │       ├───db\
│   │       │   ├───schema.sql            # 数据库建表脚本
│   │       │   ├───test_data.sql         # 测试数据脚本
│   │       │   └───add_directors_actors.sql  # 导演演员数据脚本
│   │       ├───mappers\                   # MyBatis XML 映射
│   │       │   ├───UserMapper.xml
│   │       │   ├───MovieMapper.xml
│   │       │   ├───RatingMapper.xml
│   │       │   ├───GenreMapper.xml
│   │       │   ├───DirectorMapper.xml
│   │       │   └───ActorMapper.xml
│   │       └───static\
│   │           └───index.html
│   └───test\
│       └───java\
│           └───com\
│               └───lv\
│                   └───rc\
│                       ├───DataImportTest.java
│                       ├───MockDataTest.java
│                       └───RcApplicationTests.java
├───pom.xml                                    # Maven 项目配置文件
├───README.md                                  # 项目说明文档
├───智能电影推荐系统设计文档.md                 # 详细设计文档
├───创新方案-实时新片推荐系统.md               # 创新方案文档
└───.gitignore                                 # Git 忽略配置
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0
- Neo4j 4.4
- Redis 6.x
- Python 3.8+
- Node.js 16+

### 后端启动

```bash
# 进入项目目录
cd F:\JavaWEB\RC

# 配置数据库连接
# 编辑 src/main/resources/application.yml

# 编译项目
mvn clean compile

# 启动项目
mvn spring-boot:run

# 或使用 Java 17 直接运行
"C:\Users\Aisen\.jdks\corretto-17.0.12\bin\java.exe" -jar target/RC-0.0.1-SNAPSHOT.jar
```

### 数据库初始化

```bash
# 创建数据库并执行建表脚本
mysql -u root -p123456 < src/main/resources/db/schema.sql

# 执行测试数据脚本（包含用户、电影、评分）
mysql -u root -p123456 rc_movie < src/main/resources/db/test_data.sql

# 执行导演、演员和关联数据脚本
mysql -u root -p123456 rc_movie < src/main/resources/db/add_directors_actors.sql
```

## API接口文档

### 推荐相关

- `GET /api/recommendations/user/{userId}?topN=10` - **混合推荐**（ItemCF + 知识图谱式推荐 + 新片；权重默认 **0.35 / 0.35 / 0.3**，可配置）
- `GET /api/recommendations/item-cf/{userId}?topN=10` - 基于物品的协同过滤（单路）
- `GET /api/recommendations/user-cf/{userId}?topN=10&k=10` - 接口保留；当前实现中与 **ItemCF 同路径**（混合推荐未使用 UserCF）
- `GET /api/recommendations/similar/{movieId}?topN=10` - 获取相似电影

### 知识图谱相关

- `GET /api/graph/recommend/{userId}?topN=10` - 知识图谱推荐
- `GET /api/graph/related/{movieId}?topN=10` - 获取相关电影
- `GET /api/graph/stats` - 获取统计信息

### 电影相关

- `GET /api/movies` - 获取电影列表（支持分页）
- `GET /api/movies/{id}` - 获取电影详情
- `GET /api/movies/search?keyword=xxx` - 搜索电影
- `GET /api/movies/popular?limit=10` - 获取热门电影
- `GET /api/movies/latest?limit=10` - 获取最新电影
- `GET /api/movies/new?limit=10` - 获取新上映电影（爬虫数据）
- `GET /api/movies/stats` - 获取电影统计信息
- `POST /api/movies`、`PUT /api/movies/{id}`、`DELETE /api/movies/{id}` - 电影写操作（**需 ROLE_ADMIN + JWT**；管理端 UI 优先走下方 `/api/admin/movies`）

### 管理后台（`/api/admin/**`，ROLE_ADMIN）

- `POST /api/admin/login` - 管理员登录，返回 JWT（需账号 `role=ADMIN`）
- `GET /api/admin/me` - 当前管理员信息
- `GET /api/admin/users` - 用户分页（禁用/启用/重置密码等见控制器）
- `GET/POST/PUT/DELETE /api/admin/genres|directors|actors|ratings|favorites` - 实体管理（软删）
- `GET /api/admin/comments` - 评论分页列表；`DELETE /api/admin/comments/{id}` - 评论软删
- `GET /api/admin/movies` - **影片管理端分页列表**（支持 `keyword`、`source`、`releaseDateStart/end`、`ratingMin/max`、`runtimeMin/max`、`hasPoster`、`sortBy`、`sortOrder`）
- `POST/PUT/DELETE /api/admin/movies` - **影片创建/更新/删除**（与前台 `/api/movies` 写接口二选一；前端管理页统一使用本组）
- `GET /api/admin/movies/import-template` - 下载影片 Excel 导入模板（`movies` sheet，支持 `-` 作为空值占位）
- `POST /api/admin/movies/import-excel` - 导入影片 Excel（幂等 upsert：`title + releaseDate`；可补齐演员/导演/类型与关系，导入后触发 Neo4j 全量同步）
- `GET /api/admin/dashboard/stats` - Dashboard 扩展统计（用户/影片/评论总量 + 近7天新增）
- `GET /api/admin/audit-logs`、`GET /api/admin/audit-logs/{id}` - 管理员审计日志查询（分页/筛选/排序/详情）
- `GET /api/admin/movies/new-count` - 新增影片数量统计；`POST /api/admin/crawler/trigger` 等运营接口见 `AdminController`

### 用户相关

- `POST /api/users/register` - 用户注册
- `POST /api/users/login` - 用户登录
- `GET /api/users/{id}` - 获取用户信息
- `GET /api/users` - 获取所有用户

### 评分相关

- `POST /api/ratings` - 提交评分
- `GET /api/ratings/user/{userId}` - 获取用户的所有评分
- `GET /api/ratings/movie/{movieId}` - 获取电影的所有评分
- `GET /api/ratings/user/{userId}/movie/{movieId}` - 获取用户对某部电影的评分
- `GET /api/ratings/user/{userId}/stats` - 获取用户评分统计
- `GET /api/ratings/stats` - 获取评分统计信息

### 健康检查

- `GET /api/health` - 健康检查
- `GET /api/health/stats` - 获取系统统计
- `GET /api/health/db` - 测试数据库连接

## 开发进度

当前开发阶段：**知识图谱集成完成** ✅

已完成任务：
- [x] 项目结构规划
- [x] 技术栈选型
- [x] 文档框架搭建
- [x] Spring Boot 基础项目搭建
- [x] Maven 依赖配置
- [x] Java 编译器配置（Java 17）
- [x] 项目构建成功
- [x] MySQL 数据库表结构设计（9张核心表）
- [x] SQL 建表脚本创建（schema.sql）
- [x] Entity 实体类实现（User, Movie, Rating, Genre, Director, Actor）
- [x] MyBatis Mapper 接口实现（6个Mapper）
- [x] MyBatis XML 映射文件实现（6个XML）
- [x] Neo4j 节点类实现（5个Node）
- [x] Neo4j Repository 接口实现（MovieRepository）
- [x] Service 业务层实现（6个Service）
- [x] Controller 接口实现（6个Controller）
- [x] 统一响应格式（Result）
- [x] 全局异常处理（GlobalExceptionHandler）
- [x] Spring Security 配置（允许所有请求）
- [x] 测试数据导入（20用户/20电影/225评分）
- [x] 导演、演员和关联数据导入（20导演/40演员）
- [x] 协同过滤算法实现（ItemCF；UserCF 类存在，混合推荐以 ItemCF+KG+新片 为准）
- [x] 知识图谱推荐算法实现
- [x] 混合推荐策略实现
- [x] 推荐算法测试通过
- [x] Neo4j 数据导入工具实现
- [x] Neo4j 知识图谱数据导入
- [x] 知识图谱测试通过

待办任务（随迭代更新，详见 [PROJECT_TODO.md](PROJECT_TODO.md)）：
- [x] 系统测试与交付文档（[docs/SYSTEM_TEST_REPORT.md](docs/SYSTEM_TEST_REPORT.md)、[docs/SMOKE_TESTS.md](docs/SMOKE_TESTS.md)）
- [ ] 可选：暗色模式、性能优化、运营看板、审计日志查询页等

详细开发日志请参考：[PROJECT_TODO.md](PROJECT_TODO.md)

## 核心算法

### 1. 协同过滤（Collaborative Filtering）

- **Item-based CF**：基于物品相似度矩阵（主路径）
- **User-based CF**：实现保留；**混合推荐未融合**；`/api/recommendations/user-cf` 当前与 ItemCF 一致

### 2. 知识图谱推荐（Knowledge Graph）

- 基于导演关系推荐（权重 0.4）
- 基于演员关系推荐（权重 0.3）
- 基于类型关系推荐（权重 0.3）

### 3. 混合推荐策略（与 `RecommendationServiceImpl` 一致）

- Item-based CF（默认权重 **0.35**，`rc.recommendation.item-cf.weight`）
- 知识图谱式推荐（导演/演员/类型，默认 **0.35**，`rc.recommendation.knowledge-graph.weight`）
- 新片推荐（默认 **0.3**，`rc.recommendation.new-movie.weight`）

融合时对各路结果用「条目分数 + 排名 × 路权重」累加后排序取 TopN。

### 4. 新片推荐（New Movie Recommendation）

- 最近窗口内爬取的新片（`source=crawler`）按导演/演员/类型与用户高评分影片偏好匹配
- 窗口内无新片或匹配分为空时，**融合全库热门中与偏好相近的历史影片**作为补充，再回退至热门新片冷启动（见 `NewMovieRecommendation`）
- 与 ItemCF、知识图谱三路结果在 `RecommendationServiceImpl` 中加权融合

## 性能指标（目标/经验值，正式指标需离线或在线实验测定）

- 推荐响应时间：目标 &lt; 1s（视缓存与数据规模）
- 支持用户数：设计目标 1000+（未压测则以实际环境为准）
- 新片更新频率：由爬虫/定时任务配置（如 `rc.recommendation.new-movie.cron`）

缓存与接口优化（Redis、ItemCF 矩阵 Caffeine、知识图谱单次全表、Graph 批量查片、开发 Profile 等）详见仓库内 [`PERFORMANCE_OPTIMIZATION.md`](PERFORMANCE_OPTIMIZATION.md)。

## 贡献指南

欢迎提交Issue和Pull Request！

## 许可证

MIT License

## 联系方式

- 项目负责人：ALE
- 项目仓库：https://gitee.com/ale544/rc.git

---

**最后更新时间**：2026-04-20
**项目版本**：v3.2
**项目状态**：管理端运营化能力已补齐（Dashboard 聚合统计、审计日志查询页、细粒度筛选 SQL），主链路与源码对齐

## 答辩演示建议路径

1. **注册/登录** → 前端登录页或 `POST /api/users/register`、`POST /api/users/login`
2. **产生行为数据** → 电影详情页 **提交评分**（`POST /api/ratings`）
3. **查看混合推荐** → 首页登录后 **「为你推荐」**（`GET /api/recommendations/user/{userId}`，见 `rc-frontend/src/views/Home.vue`）
4. **单路对比（可选）** → `GET /api/recommendations/item-cf/{userId}`（纯 ItemCF）、`GET /api/graph/recommend/{userId}`（图谱式推荐）；新片成分已并入混合推荐，也可对照「最新上映」列表与爬虫数据