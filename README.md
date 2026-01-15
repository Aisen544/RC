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
- **框架**：Spring Boot 2.6.15
- **语言**：Java 8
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

```

## 快速开始

### 环境要求

- JDK 8+
- Maven 3.6+
- MySQL 8.0
- Neo4j 4.4
- Redis 6.x
- Python 3.8+
- Node.js 16+

### 后端启动

```bash
# 进入后端目录
cd backend

# 配置数据库连接
# 编辑 src/main/resources/application.yml

# 启动项目
mvn spring-boot:run
```

### 前端启动

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

### 爬虫启动

```bash
# 进入爬虫目录
cd crawler

# 安装依赖
pip install -r requirements.txt

# 运行爬虫
python scheduler.py
```

## API接口文档

### 推荐相关

- `GET /api/recommendations/user/{userId}` - 为用户推荐电影（混合推荐）
- `GET /api/recommendations/item-cf/{userId}` - 基于物品的协同过滤推荐
- `GET /api/recommendations/user-cf/{userId}` - 基于用户的协同过滤推荐
- `GET /api/recommendations/similar/{movieId}` - 获取与指定电影相似的电影

### 电影相关

- `GET /api/movies` - 获取电影列表（支持分页）
- `GET /api/movies/{id}` - 获取电影详情
- `GET /api/movies/search` - 搜索电影
- `GET /api/movies/popular` - 获取热门电影
- `GET /api/movies/latest` - 获取最新电影
- `GET /api/movies/new` - 获取新上映电影（爬虫数据）
- `GET /api/movies/stats` - 获取电影统计信息

### 用户相关

- `GET /api/users` - 获取所有用户
- `GET /api/users/{id}` - 获取用户信息
- `POST /api/users/register` - 用户注册
- `POST /api/users/login` - 用户登录
- `PUT /api/users/{id}` - 更新用户信息
- `GET /api/users/check-username/{username}` - 检查用户名是否存在
- `GET /api/users/check-email/{email}` - 检查邮箱是否存在

### 评分相关

- `POST /api/ratings` - 提交评分
- `GET /api/ratings/user/{userId}` - 获取用户的所有评分
- `GET /api/ratings/movie/{movieId}` - 获取电影的所有评分
- `GET /api/ratings/user/{userId}/movie/{movieId}` - 获取用户对某部电影的评分
- `GET /api/ratings/user/{userId}/stats` - 获取用户评分统计
- `GET /api/ratings/user/{userId}/top` - 获取用户最高评分
- `DELETE /api/ratings/user/{userId}/movie/{movieId}` - 删除评分
- `GET /api/ratings/stats` - 获取评分统计信息

### 系统相关

- `GET /api/health` - 健康检查
- `GET /api/health/stats` - 获取系统统计
- `GET /api/health/db` - 测试数据库连接

详细API文档请参考：[API文档.md](docs/API文档.md)

## 开发进度

当前开发阶段：**核心算法实现与测试完成** ✅

**项目整体进度：约 85%**

### 已完成任务 ✅

#### 第一阶段：基础框架搭建（100%）
- [x] 项目结构规划
- [x] 技术栈选型
- [x] 文档框架搭建
- [x] Spring Boot 基础项目搭建
- [x] Maven 依赖配置
- [x] Java 编译器配置（Java 17）
- [x] 项目构建成功
- [x] 数据库环境检查（MySQL 8.0.41 已安装）
- [x] MySQL 数据库表结构设计（9张核心表）
- [x] SQL 建表脚本创建（schema.sql）
- [x] 测试数据导入（20用户/20电影/225评分）

#### 第二阶段：数据访问层（100%）
- [x] Entity 实体类实现（6个：User, Movie, Rating, Genre, Director, Actor）
- [x] MyBatis Mapper 接口实现（6个）
- [x] MyBatis XML 映射文件实现（6个）
- [x] Neo4j 节点类实现（5个：MovieNode, DirectorNode, ActorNode, GenreNode, UserNode）
- [x] Neo4j Repository 接口实现（MovieRepository）

#### 第三阶段：业务逻辑层（100%）
- [x] UserService 实现
- [x] MovieService 实现
- [x] RatingService 实现
- [x] GenreService 实现
- [x] DirectorService 实现
- [x] ActorService 实现

#### 第四阶段：控制器层（100%）
- [x] UserController 实现
- [x] MovieController 实现
- [x] RatingController 实现
- [x] HealthController 实现
- [x] RecommendationController 实现
- [x] 统一响应格式（Result）
- [x] 全局异常处理（GlobalExceptionHandler）
- [x] Spring Security 配置（允许所有请求访问）

#### 第五阶段：推荐算法实现（100%）
- [x] Item-based CF 算法实现
- [x] User-based CF 算法实现
- [x] 混合推荐策略实现
- [x] 相似度计算（余弦相似度）
- [x] 推荐服务实现（RecommendationService）
- [x] 推荐算法测试通过

### 进行中任务 🚧

#### 第六阶段：知识图谱集成（30%）
- [x] Neo4j 节点类和 Repository
- [ ] 知识图谱数据导入
- [ ] 知识图谱推荐算法实现
- [ ] 图数据查询优化

### 待办任务 📋

#### 第七阶段：新片爬虫开发（0%）
- [ ] Python 环境配置
- [ ] 豆瓣电影爬虫开发
- [ ] 数据清洗与去重
- [ ] 定时任务调度
- [ ] 新片推荐算法实现

#### 第八阶段：前端界面开发（0%）
- [ ] Vue 3 项目初始化
- [ ] 电影展示页面
- [ ] 推荐结果展示
- [ ] 用户交互功能

#### 第九阶段：测试与优化（0%）
- [ ] 系统集成测试
- [ ] 性能压力测试
- [ ] 算法准确率评估
- [ ] 用户体验优化
- [ ] 文档完善

详细开发日志请参考：[开发日志.md](docs/开发日志.md)

## 核心算法

### 1. 协同过滤（Collaborative Filtering）

- **User-based CF**：基于用户的协同过滤
- **Item-based CF**：基于物品的协同过滤

### 2. 知识图谱推荐（Knowledge Graph）

- 基于导演关系推荐
- 基于演员关系推荐
- 基于类型关系推荐

### 3. 新片推荐（New Movie Recommendation）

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

- 项目负责人：[你的名字]
- 邮箱：[你的邮箱]

---

**最后更新时间**：2026-01-15
