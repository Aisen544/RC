# 智能电影推荐系统 - iFlow 上下文文档

## 项目概述

这是一个基于 Spring Boot 的智能电影推荐系统，结合协同过滤算法、知识图谱和实时新片爬取功能。该系统旨在解决传统推荐系统只能推荐历史电影的问题，通过实时爬取最新上映电影并提供个性化推荐，显著提升用户体验和系统实用价值。

**项目类型**: Java 后端 + Vue 3 前端（全栈应用）  
**开发阶段**: 前端核心功能开发完成，系统基本可用 ✅  
**主要目标**: 构建一个融合多种推荐算法的智能电影推荐系统

## 技术栈

### 后端技术
- **框架**: Spring Boot 2.7.18
- **语言**: Java 17
- **构建工具**: Maven
- **数据库**:
  - MySQL 8.0（关系数据存储）
  - Neo4j 4.4（知识图谱）
  - Redis 6.x（缓存）
- **ORM/数据访问**:
  - MyBatis 2.2.2
  - Spring Data JPA
  - Spring Data Neo4j
- **推荐算法**:
  - Apache Mahout 0.13.0
  - Apache Commons Math 3.6.1
- **工具库**:
  - Hutool 5.8.20（Java 工具类）
  - Gson 2.10.1（JSON 处理）
  - Lombok（代码简化）

### 前端技术
- **框架**: Vue 3.4.0
- **构建工具**: Vite 5.0.0
- **UI 组件**: Element Plus 2.5.0
- **状态管理**: Pinia 2.1.0
- **路由管理**: Vue Router 4.2.0
- **HTTP 客户端**: Axios 1.6.0
- **样式预处理**: Sass 1.69.0

### 爬虫技术（已完成 ✅）
- **语言**: Python 3.8+
- **工具**: Requests, BeautifulSoup
- **数据源**: 豆瓣（主）+ TMDB（备用）
- **调度**: Spring Boot 定时任务（每日凌晨 2 点）
- **存储**: MySQL + Neo4j 双存储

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
│   │   │               │   ├───KnowledgeGraphRecommendation.java  # 知识图谱推荐
│   │   │               │   └───NewMovieRecommendation.java       # 新片推荐
│   │   │               ├───config\                     # 配置类
│   │   │               │   ├───RedisConfig.java        # Redis 缓存配置
│   │   │               │   ├───SecurityConfig.java     # Spring Security 配置
│   │   │               │   └───SwaggerConfig.java      # Swagger API 文档
│   │   │               ├───controller\                 # 控制器层（7个）
│   │   │               │   ├───AdminController.java    # 管理接口
│   │   │               │   ├───GraphController.java    # 知识图谱接口
│   │   │               │   ├───HealthController.java   # 健康检查
│   │   │               │   ├───MovieController.java    # 电影接口
│   │   │               │   ├───RatingController.java   # 评分接口
│   │   │               │   ├───RecommendationController.java  # 推荐接口
│   │   │               │   └───UserController.java    # 用户接口
│   │   │               ├───dto\                        # 数据传输对象
│   │   │               ├───entity\                     # 实体类
│   │   │               ├───exception\                  # 异常处理
│   │   │               ├───mapper\                     # MyBatis Mapper
│   │   │               ├───neo4j\                      # Neo4j 节点类
│   │   │               ├───repository\                 # Neo4j Repository
│   │   │               ├───schedule\                    # 定时任务
│   │   │               │   └───CrawlerScheduler.java    # 新片爬虫调度（每日 6 点）
│   │   │               ├───service\                    # 服务层
│   │   │               └───util\                       # 工具类
│   │   └───resources\
│   │       ├───application.yml           # 应用配置文件
│   │       ├───db\                        # 数据库脚本
│   │       │   ├───schema.sql            # 建表脚本
│   │       │   ├───test_data.sql         # 测试数据
│   │       │   ├───add_directors_actors.sql  # 导演演员数据
│   │       │   ├───create_indexes.sql   # 索引脚本
│   │       │   └───clean_poster_urls.sql    # 海报 URL 清理
│   │       └───mappers\                   # MyBatis XML 映射
│   └───test\
├───pom.xml                                    # Maven 项目配置文件
├───README.md                                  # 项目说明文档
├───PROJECT_TODO.md                            # 项目进度规划
├───智能电影推荐系统设计文档.md                 # 详细设计文档
├───创新方案-实时新片推荐系统.md               # 创新方案文档
└───.gitignore                                 # Git 忽略配置
```

## 构建和运行

### 环境要求
- JDK 17+
- Maven 3.6+
- MySQL 8.0
- Neo4j 4.4
- Redis 6.x
- Python 3.8+（用于爬虫）
- Node.js 16+（用于前端）

### 构建项目
```bash
# 编译项目
mvn clean compile

# 打包项目
mvn clean package

# 跳过测试打包
mvn clean package -DskipTests
```

### 运行项目
```bash
# 使用 Maven 运行
mvn spring-boot:run

# 使用 Java 17 运行打包后的 JAR
"C:\Users\Aisen\.jdks\corretto-17.0.12\bin\java.exe" -jar target/RC-0.0.1-SNAPSHOT.jar
```

### 数据库初始化
```bash
# 创建数据库并执行建表脚本
mysql -u root -p123456 < src/main/resources/db/schema.sql

# 执行测试数据脚本
mysql -u root -p123456 rc_movie < src/main/resources/db/test_data.sql

# 执行导演、演员和关联数据脚本
mysql -u root -p123456 rc_movie < src/main/resources/db/add_directors_actors.sql
```

### 应用配置
应用运行在端口 `8080`，可在 `application.yml` 中修改。

## 核心功能模块

### 1. 协同过滤推荐（已完成 ✅）
- **User-based CF**: 基于用户的协同过滤
- **Item-based CF**: 基于物品的协同过滤
- 使用 Apache Mahout 库实现

### 2. 知识图谱推荐（已完成 ✅）
- 基于导演关系推荐（权重 0.4）
- 基于演员关系推荐（权重 0.3）
- 基于类型关系推荐（权重 0.3）
- 使用 MySQL 数据库查询

### 3. 新片推荐（创新点，计划中 📋）
- 实时爬取豆瓣新上映电影（每日凌晨 6 点定时任务）
- 基于用户历史偏好匹配新片
- 知识图谱关系推荐
- 使用 Python 爬虫 + Spring Boot 集成
- **新片判定规则**：
  - 数据来源维度：`movie.source = 'crawler'` 视为由爬虫写入的新片数据；
  - 时间维度（当前实现）：使用 `movie.imported_at` 作为首次导入时间，按窗口筛选，例如最近 30 天；
  - 后续将通过新增 `first_imported_at` 字段，将“首导入时间”和“最后同步时间”区分开，用 `first_imported_at` 更精确地判定新片。

### 4. 混合推荐策略（已完成 ✅）
- 融合协同过滤和知识图谱推荐
- 动态权重调整
- 多样化推荐

## 开发约定

### 代码规范
- 使用 Java 17 语法
- 遵循 Spring Boot 最佳实践
- 使用 Lombok 简化实体类
- Controller 层使用 `@Controller` 或 `@RestController` 注解
- Service 层使用 `@Service` 注解
- Mapper/Repository 层使用 `@Mapper` 或 `@Repository` 注解
- 每次推进时同步相关文档

### 包结构约定
```
com.lv.rc
├── controller/      # 控制器层
├── service/         # 业务逻辑层
├── mapper/          # MyBatis 数据访问层
├── repository/      # JPA/Neo4j 数据访问层
├── entity/          # 实体类
├── dto/             # 数据传输对象
├── config/          # 配置类
├── util/            # 工具类
├── algorithm/       # 推荐算法
└── exception/       # 异常处理
```

### API 接口规范
- 使用 RESTful 风格
- 统一返回格式：
```json
{
  "success": true,
  "data": {},
  "message": "",
  "timestamp": 1234567890
}
```

### 数据库命名约定
- MySQL 表名使用小写加下划线：`user_rating`
- 字段名使用小写加下划线：`user_id`, `movie_id`
- Neo4j 节点标签使用大写驼峰：`Movie`, `User`
- Neo4j 关系类型使用大写下划线：`DIRECTED_BY`, `ACTED_BY`

## 当前开发状态

### 已完成 ✅
- [x] 项目结构规划
- [x] 技术栈选型
- [x] Spring Boot 基础项目搭建
- [x] Maven 依赖配置
- [x] MySQL 数据库表结构设计（9张核心表）
- [x] SQL 建表脚本创建（schema.sql）
- [x] 测试数据导入（20用户/20电影/225评分）
- [x] 导演、演员和关联数据导入（20导演/40演员）
- [x] Entity 实体类实现（User, Movie, Rating, Genre, Director, Actor）
- [x] MyBatis Mapper 接口实现（6个Mapper）
- [x] MyBatis XML 映射文件实现（6个XML）
- [x] Neo4j 节点类实现（5个Node）
- [x] Neo4j Repository 接口实现（MovieRepository）
- [x] Service 业务层实现（6个Service）
- [x] Controller 接口实现（7个Controller）
- [x] 统一响应格式（Result）
- [x] 全局异常处理（GlobalExceptionHandler）
- [x] Spring Security 配置（允许所有请求）
- [x] 协同过滤算法实现（ItemCF + UserCF）
- [x] 知识图谱推荐算法实现
- [x] 混合推荐策略实现
- [x] MovieServiceImpl 优化（移除模拟数据，使用真实查询）
- [x] 推荐算法测试通过
- [x] Neo4j 数据导入工具实现
- [x] Neo4j 知识图谱数据导入
- [x] 知识图谱测试通过
- [x] 前端项目初始化（Vue 3 + Vite + Element Plus）
- [x] 前端项目结构搭建
- [x] 首页推荐展示（热门、新片、个性化）
- [x] 电影卡片组件
- [x] API 接口封装（7个模块）
- [x] 用户状态管理（Pinia）
- [x] 路由配置与导航守卫
- [x] 用户登录/注册功能（带完整表单验证）
- [x] 个人中心页面（用户信息、评分统计、评分历史）
- [x] 编辑资料功能
- [x] 电影详情页（完整信息展示）
- [x] 评分功能（半星评分、评分描述）
- [x] 评分统计（用户评分列表、评分分布图）
- [x] 修改评分功能
- [x] 前后端联调测试
- [x] 新片定时任务调度（CrawlerScheduler，每日 2 点）
- [x] Redis 缓存（热门/最新/个性化推荐）
- [x] 搜索功能（后端 GET /api/movies/search + 前端 Search 页）
- [x] Python 爬虫开发完成（豆瓣 + TMDB 双数据源）
- [x] 爬虫去重机制（标题+年份去重）
- [x] 爬虫数据写入 MySQL 成功

### 待开发 📋
- [ ] 新片推荐算法与融合
- [ ] 收藏功能
- [ ] 评论功能
- [ ] 暗色模式
- [ ] 系统测试与优化

## 核心算法设计

### 协同过滤算法
- 使用 Apache Mahout 库
- 实现基于用户和基于物品的协同过滤
- 余弦相似度计算
- 时间衰减因子

### 知识图谱推荐
- 基于导演关系推荐（权重 0.4）
- 基于演员关系推荐（权重 0.3）
- 基于类型关系推荐（权重 0.3）
- 多维度关系权重融合

### 新片推荐算法（创新点）
- 爬虫数据源：豆瓣、IMDb
- 基于用户历史偏好匹配
- 导演/演员/类型关系推荐
- 冷启动策略

## 重要文件说明

### pom.xml
Maven 项目配置文件，包含所有依赖项：
- Spring Boot 相关依赖
- MyBatis、JPA、Neo4j 数据访问
- Apache Mahout 推荐算法库
- Hutool、Gson 工具库

### application.yml
应用配置文件：
- 服务器端口配置
- MyBatis 映射文件位置
- 实体类包路径配置
- MySQL、Neo4j、Redis 连接配置

### 智能电影推荐系统设计文档.md
详细的系统设计文档，包含：
- 系统架构设计
- 核心模块设计
- 开发任务分解
- 技术解决方案
- 风险评估与应对

### 创新方案-实时新片推荐系统.md
创新方案文档，包含：
- 实时新片爬取与推荐系统设计
- 核心架构设计
- 关键模块实现代码
- 爬虫数据源选择
- 创新亮点总结
- 答辩讲稿

## 性能指标

- 推荐响应时间：< 1秒
- 支持用户数：1000+
- 推荐准确率：> 80%
- 新片更新频率：每日

## 常见问题

### Q: 如何修改数据库连接配置？
A: 在 `application.yml` 中修改 MySQL、Neo4j、Redis 连接配置

### Q: 如何添加新的 API 接口？
A: 在 `com.lv.rc.controller` 包下创建新的 Controller 类，使用 `@RestController` 或 `@Controller` 注解

### Q: 如何集成新的推荐算法？
A: 在 `com.lv.rc.algorithm` 包下创建算法实现类，并在 Service 层调用

### Q: 如何运行爬虫？
A: 爬虫使用 Python 开发，需单独安装 Python 环境和依赖，然后运行爬虫脚本

## 开发建议

1. **分阶段实施**: 先完成基础功能，再逐步添加创新点
2. **持续测试**: 每完成一个模块都进行测试验证
3. **文档同步**: 开发过程中同步更新文档
4. **代码规范**: 遵循 Spring Boot 最佳实践和项目约定

## 联系方式

- 项目负责人：ALE
- 项目仓库：https://gitee.com/ale544/rc.git

---

**最后更新时间**: 2026-03-11
**文档版本**: v3.4
**项目状态**: 爬虫功能开发完成；去重和数据库兼容性问题已修复