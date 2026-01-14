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

- `GET /api/recommend/{userId}` - 获取用户推荐列表
- `GET /api/recommend/new/{userId}` - 获取新片推荐

### 电影相关

- `GET /api/movies` - 获取电影列表
- `GET /api/movies/{id}` - 获取电影详情
- `GET /api/movies/new` - 获取新上映电影

### 用户相关

- `POST /api/users/register` - 用户注册
- `POST /api/users/login` - 用户登录
- `GET /api/users/{id}` - 获取用户信息

详细API文档请参考：[API文档.md](docs/API文档.md)

## 开发进度

当前开发阶段：**数据库设计与实体类开发** 🚧

已完成任务：
- [x] 项目结构规划
- [x] 技术栈选型
- [x] 文档框架搭建
- [x] Spring Boot 基础项目搭建
- [x] Maven 依赖配置（使用 mahout-math:0.13.0）
- [x] Java 编译器配置（Java 17）
- [x] 项目构建成功
- [x] 数据库环境检查（MySQL 8.0.41 已安装）
- [x] MySQL 数据库表结构设计（9张核心表）
- [x] SQL 建表脚本创建（schema.sql）
- [x] Entity 实体类实现（User, Movie, Rating, Genre, Director, Actor）
- [x] MyBatis Mapper 接口实现（6个Mapper）
- [x] Neo4j 节点类实现（5个Node）
- [x] Neo4j Repository 接口实现（MovieRepository）

进行中任务：
- [ ] Redis 6.x 安装与配置
- [ ] Neo4j 4.4 安装与配置
- [ ] MyBatis XML 映射文件编写
- [ ] 导入 MovieLens 数据集

待办任务：
- [ ] 实现基础 Service 业务层
- [ ] 实现基础 Controller 接口
- [ ] 协同过滤算法实现
- [ ] 知识图谱推荐算法实现
- [ ] 新片爬虫开发
- [ ] 前端界面开发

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

**最后更新时间**：2025-01-09
