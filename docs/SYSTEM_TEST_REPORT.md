# 系统测试报告（精简版）

**项目**: 智能电影推荐系统  
**更新日期**: 2026-04-17  

## 1. 测试范围

- 后端：`mvn -DskipTests compile`（编译与依赖完整性）
- 前端：`npm run build`（生产构建）
- 主流程：见 [SMOKE_TESTS.md](SMOKE_TESTS.md)（注册登录、首页、搜索、详情、评分、收藏、评论、个人中心、管理端登录与影片管理）

## 2. 自动化执行结果

| 项 | 命令 | 结果 |
|----|------|------|
| Maven 编译 | `mvn -q -DskipTests compile` | 通过 |
| 前端构建 | `cd rc-frontend && npm run build` | 通过 |

## 3. 结论

- 当前代码在以上命令下可成功编译与构建，具备进一步手工冒烟测试的基础。
- 完整业务路径需在本地启动 MySQL / Neo4j / Redis 与 `Spring Boot`、`npm run dev` 后按 [SMOKE_TESTS.md](SMOKE_TESTS.md) 逐项勾选。

## 4. 已知与说明

- 爬虫对豆瓣请求可能返回 429：已在 [crawler/core/requester.py](../crawler/core/requester.py) 中增加 `Retry-After` 解析与退避重试；可通过环境变量 `DOUBAN_HTTP_PROXY` 或 [crawler/config.py](../crawler/config.py) 中 `DOUBAN_CONFIG["proxies"]` 配置代理。
- 爬取数据的管理与影片数据已在后台 **影片管理** 中体现，**未单独增加**「爬虫专用管理页」（与定时任务、MySQL 数据一致即可）。

## 5. 修订记录

| 日期 | 说明 |
|------|------|
| 2026-04-17 | 初版：与冒烟清单、构建命令对齐 |
