# 智能电影推荐系统 - iFlow 上下文文档

## 项目概述

这是一个基于 Spring Boot 的智能电影推荐系统，结合协同过滤算法、知识图谱和实时新片爬取功能。该系统旨在解决传统推荐系统只能推荐历史电影的问题，通过实时爬取最新上映电影并提供个性化推荐，显著提升用户体验和系统实用价值。

**项目类型**: Java 后端项目（Spring Boot 应用）  
**开发阶段**: 基础框架搭建阶段 🚧  
**主要目标**: 构建一个融合多种推荐算法的智能电影推荐系统

## 技术栈

### 后端技术
- **框架**: Spring Boot 2.6.13
- **语言**: Java 8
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

### 前端技术（计划中）
- **框架**: Vue 3
- **UI 组件**: Element Plus
- **HTTP 客户端**: Axios

### 爬虫技术（计划中）
- **语言**: Python 3.8+
- **工具**: Selenium, BeautifulSoup, Requests
- **调度**: APScheduler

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
│   │   │               └───demos\
│   │   │                   └───web\
│   │   │                       ├───BasicController.java      # 基础控制器示例
│   │   │                       ├───PathVariableController.java # 路径变量控制器示例
│   │   │                       └───User.java                  # 用户实体示例
│   │   └───resources\
│   │       ├───application.properties           # 应用配置文件
│   │       └───static\
│   │           └───index.html                  # 静态页面示例
│   └───test\
│       └───java\
│           └───com\
│               └───lv\
│                   └───rc\
│                       └───RcApplicationTests.java  # 测试类
├───pom.xml                                    # Maven 项目配置文件
├───README.md                                  # 项目说明文档
├───智能电影推荐系统设计文档.md                 # 详细设计文档
├───创新方案-实时新片推荐系统.md               # 创新方案文档
└───.gitignore                                 # Git 忽略配置
```

## 构建和运行

### 环境要求
- JDK 8+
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

# 使用 Java 运行打包后的 JAR
java -jar target/RC-0.0.1-SNAPSHOT.jar
```

### 测试项目

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=RcApplicationTests
```

### 应用配置

应用运行在端口 `8080`，可在 `application.properties` 中修改：

```properties
# 应用服务 WEB 访问端口
server.port=8080

# MyBatis 配置
mybatis.mapper-locations=classpath:mappers/*xml
mybatis.type-aliases-package=com.lv.rc.mybatis.entity
```

### 访问示例接口

项目启动后，可以访问以下示例接口：

- `http://127.0.0.1:8080/hello?name=lisi` - Hello 接口
- `http://127.0.0.1:8080/user` - 获取用户信息
- `http://127.0.0.1:8080/html` - 静态页面
- `http://127.0.0.1:8080/user/123/roles/222` - 路径变量示例

## 核心功能模块

### 1. 协同过滤推荐（计划中）
- **User-based CF**: 基于用户的协同过滤
- **Item-based CF**: 基于物品的协同过滤
- 使用 Apache Mahout 库实现

### 2. 知识图谱推荐（计划中）
- 基于导演关系推荐
- 基于演员关系推荐
- 基于类型关系推荐
- 使用 Neo4j 图数据库

### 3. 新片推荐（创新点，计划中）
- 实时爬取豆瓣新上映电影
- 基于用户历史偏好匹配新片
- 知识图谱关系推荐
- 使用 Python 爬虫 + Spring Boot 集成

### 4. 混合推荐策略（计划中）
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
├── crawler/         # 爬虫相关（新增）
└── algorithm/       # 推荐算法（新增）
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
- [x] 适配 Neo4j 5.2.0 的 JDK 17
- [x] MySQL 数据库表结构设计（9张核心表）
- [x] SQL 建表脚本创建（schema.sql）
- [x] 测试数据导入（20用户/20电影/225评分）
- [x] Entity 实体类实现（User, Movie, Rating, Genre, Director, Actor）
- [x] MyBatis Mapper 接口实现（6个Mapper）
- [x] MyBatis XML 映射文件实现（6个XML）
- [x] Neo4j 节点类实现（5个Node）
- [x] Neo4j Repository 接口实现（MovieRepository）
- [x] Service 业务层实现（6个Service）
- [x] Controller 接口实现（5个Controller）
- [x] 统一响应格式（Result）
- [x] 全局异常处理（GlobalExceptionHandler）
- [x] Spring Security 配置
- [x] 协同过滤算法实现（ItemCF + UserCF）
- [x] 混合推荐策略实现
- [x] 推荐算法测试通过

### 进行中 🚧
- [ ] 知识图谱数据导入
- [ ] 知识图谱推荐算法实现
- [ ] Redis 环境配置
- [ ] Neo4j 环境配置

### 待开发 📋
- [ ] 新片爬虫开发
- [ ] 新片推荐算法
- [ ] 前端界面开发
- [ ] 系统测试与优化

## 核心算法设计

### 协同过滤算法
- 使用 Apache Mahout 库
- 实现基于用户和基于物品的协同过滤
- 余弦相似度计算
- 时间衰减因子

### 知识图谱推荐
- 基于 Neo4j 图数据库
- Cypher 查询语言
- 多维度关系权重融合
- 图路径推荐算法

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

### application.properties
应用配置文件：
- 服务器端口配置
- MyBatis 映射文件位置
- 实体类包路径配置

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
A: 在 `application.properties` 中添加 MySQL、Neo4j、Redis 连接配置（当前文件中MySQL,neo4j已完成）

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
- 邮箱：[待填写]

---

**最后更新时间**: 2026-01-15
**文档版本**: v2.0
**项目状态**: 核心算法实现与测试完成