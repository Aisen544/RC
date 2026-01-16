# 智能电影推荐系统

## 项目简介

一个结合协同过滤算法、知识图谱和实时新片爬取的智能电影推荐系统。

## 核心特性

- **协同过滤推荐**：基于UserCF和ItemCF的传统推荐算法
- **知识图谱增强**：利用Neo4j构建电影-导演-演员-类型关系网络
- **实时新片推荐**：爬取豆瓣最新上映电影，基于用户历史偏好推荐新片
- **混合推荐策略**：融合多种推荐算法，提升推荐质量

## 技术栈

### 后端
- **框架**：Spring Boot 2.7.13
- **语言**：Java 17
- **数据库**：MySQL 8.0, Neo4j 4.4, Redis 6.x
- **ORM**：MyBatis, Spring Data Neo4j
- **推荐算法**：Apache Mahout, 自定义算法

### 前端
- **框架**：Vue 3
- **UI组件**：Element Plus
- **HTTP客户端**：Axios

### 爬虫
- **语言**：Python 3.8+
- **工具**：Selenium, BeautifulSoup, Requests
- **调度**：APScheduler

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

- `GET /api/recommendations/user/{userId}?topN=10` - 混合推荐（ItemCF + UserCF）
- `GET /api/recommendations/item-cf/{userId}?topN=10` - 基于物品的协同过滤
- `GET /api/recommendations/user-cf/{userId}?topN=10&k=10` - 基于用户的协同过滤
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

当前开发阶段：**核心算法实现与测试完成** ✅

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
- [x] 协同过滤算法实现（ItemCF + UserCF）
- [x] 知识图谱推荐算法实现
- [x] 混合推荐策略实现
- [x] 推荐算法测试通过

进行中任务：
- [ ] 知识图谱数据导入到 Neo4j
- [ ] Redis 缓存配置
- [ ] Neo4j 环境配置

待办任务：
- [ ] 新片爬虫开发
- [ ] 新片推荐算法
- [ ] 前端界面开发
- [ ] 系统测试与优化

详细开发日志请参考：[PROJECT_TODO.md](PROJECT_TODO.md)

## 核心算法

### 1. 协同过滤（Collaborative Filtering）

- **User-based CF**：基于用户的协同过滤
- **Item-based CF**：基于物品的协同过滤

### 2. 知识图谱推荐（Knowledge Graph）

- 基于导演关系推荐（权重 0.4）
- 基于演员关系推荐（权重 0.3）
- 基于类型关系推荐（权重 0.3）

### 3. 混合推荐策略

- Item-based CF（权重 0.6）
- User-based CF（权重 0.4）
- 知识图谱推荐（可融合）

### 4. 新片推荐（New Movie Recommendation）

- 实时爬取豆瓣新片
- 基于用户历史偏好匹配
- 知识图谱关系推荐

## 性能指标

- 推荐响应时间：< 1秒
- 支持用户数：1000+
- 推荐准确率：> 80%
- 新片更新频率：每日

## 贡献指南

欢迎提交Issue和Pull Request！

## 许可证

MIT License

## 联系方式

- 项目负责人：ALE
- 项目仓库：https://gitee.com/ale544/rc.git

---

**最后更新时间**：2026-01-16
**项目版本**：v2.0
**项目状态**：核心算法实现与测试完成