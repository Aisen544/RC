# 前端开发进度文档

## 最近同步（2026-04-17）

- **管理后台**：`/admin/**` 路由与 `stores/admin.js`、`api/admin.js` 已落地；管理端与前台会话分离（`adminToken` / `token`）。
- **业务页**：用户管理、**影片管理**（`MovieManagement.vue`，对接 `GET/POST/PUT/DELETE /api/admin/movies`）、类型/导演/演员、评分、收藏、评论管理等。
- **通用能力**：`composables/useAdminPagedList.js` 分页与越界回退；`utils/adminFormat.js` 时间展示等。

历史记录见下文「已完成功能」各节。

## 开发时间
2026-02-25（首版）；持续迭代至 2026-04

## 已完成功能

### 1. 项目初始化 ✅
- Vue 3.4.0 + Vite 5.0.0 项目搭建
- Element Plus 2.5.0 UI 组件库集成
- 开发/生产环境配置（.env.development, .env.production）

### 2. 项目结构 ✅
```
src/
├── api/              # API 接口封装
│   ├── index.js      # Axios 实例与拦截器（用户 token / 管理端 adminToken 分流）
│   ├── admin.js      # 管理后台接口（/api/admin/**、影片写操作 /api/admin/movies）
│   ├── graph.js      # 知识图谱接口
│   ├── movie.js      # 电影接口（前台）
│   ├── rating.js     # 评分接口
│   ├── recommendation.js  # 推荐接口
│   └── user.js       # 用户接口
├── composables/      # 组合式函数
│   └── useAdminPagedList.js  # 管理端列表分页与越界回退
├── assets/           # 静态资源
│   └── styles/
│       └── index.css # 全局样式
├── components/       # 公共组件
│   ├── Loading.vue   # 加载组件
│   ├── MovieCard.vue # 电影卡片
│   ├── RatingDisplay.vue  # 评分展示
│   └── RatingInput.vue    # 评分输入
├── router/           # 路由配置
│   └── index.js      # 路由定义与守卫（含 requiresAdmin）
├── stores/           # Pinia 状态管理
│   ├── app.js        # 应用状态
│   ├── movie.js      # 电影状态
│   ├── user.js       # 用户状态
│   └── admin.js      # 管理员会话（adminToken）
├── utils/            # 工具函数
│   └── adminFormat.js   # 管理页时间格式化等
├── views/            # 页面组件
│   ├── admin/        # 管理后台（AdminLayout、各 *Management.vue）
│   ├── Home.vue      # 首页
│   ├── Login.vue     # 登录页
│   ├── Register.vue  # 注册页
│   ├── MovieDetail.vue  # 电影详情
│   ├── Profile.vue   # 个人中心
│   ├── Search.vue    # 搜索页
│   └── NotFound.vue  # 404页
├── App.vue           # 根组件
└── main.js           # 入口文件
```

### 3. 核心功能实现 ✅

#### 3.1 HTTP 请求封装
- Axios 实例配置
- 请求拦截器（添加 token）
- 响应拦截器（统一错误处理）
- 统一响应格式处理
- Content-Type 自动设置

#### 3.2 路由系统
- 7个路由配置（首页、详情、登录、注册、搜索、个人中心、404）
- 路由守卫（登录验证；`requiresAuth` 前 `userStore.restoreUser()` 恢复本地会话）
- 动态页面标题
- 路由重定向

#### 3.3 状态管理
- 用户状态（登录信息、token、用户信息）
- 电影状态（热门、最新、搜索结果、详情）
- 应用状态（全局配置）
- 持久化存储（localStorage）

#### 3.4 首页推荐
- 顶部导航栏（logo、搜索框、用户操作）
- 新片推荐区（最新上映电影）
- 热门推荐区（热门电影）
- 个性化推荐区（登录后显示）
- 响应式网格布局

#### 3.5 电影卡片组件
- 电影海报展示（支持预览）
- 评分徽章
- 电影标题、年份、时长
- 类型标签
- 点击跳转详情
- 悬停动画效果

#### 3.6 用户系统
- 用户注册（带完整表单验证）
- 用户登录
- 退出登录
- 个人中心（用户信息、评分统计、评分历史）
- 编辑资料（昵称、邮箱）
- 表单验证（必填、格式、长度）

#### 3.7 电影详情页
- 电影海报（支持预览）
- 电影信息（标题、日期、时长、评分、简介）
- 类型标签
- 导演、演员列表
- 评分功能（半星评分、评分描述）
- 修改评分
- 用户评分列表
- 评分分布图
- 返回按钮

#### 3.8 搜索功能 ✅
- 搜索页面（Search.vue）
- 关键词搜索（GET /api/movies/search）
- 路由 /search，支持 query 参数 q

#### 3.9 API 接口
- 电影接口（列表、详情、搜索、热门、最新、新片、统计）
- 用户接口（登录、注册、信息、退出）
- 评分接口（提交、查询、用户评分列表、评分统计）
- 推荐接口（个性化推荐）
- 知识图谱接口（关系查询）
- **管理后台接口**（`admin.js`）：管理员登录、`/api/admin/users`、实体 CRUD、`/api/admin/comments`、`/api/admin/movies`（列表与写操作）等

#### 3.10 管理后台（管理员）✅
- 路由：`/admin/login`、`/admin`（子路由：dashboard、users、**movies**、genres、directors、actors、comments、ratings、favorites）
- 布局：`AdminLayout.vue` 侧栏分组导航；`meta.requiresAdmin` + `beforeEach` 校验 `adminToken`
- 影片管理：`MovieManagement.vue` 对接 `GET/POST/PUT/DELETE /api/admin/movies`（分页、关键词、来源、排序；新建/编辑表单字段与后端校验一致）
- 会话校验：`adminStore.ensureValidSession()` + `/api/admin/me`；`/api/admin/**` 返回 401 时自动清理 `adminToken` 并回跳登录
- 列表统一：`UserManagement.vue` 已迁移到 `useAdminPagedList` + `adminFormat`；`movies/users/comments` 复用 `adminListParams` 与 `useAdminListState`（筛选/分页状态持久化、失败重试）
- 性能预埋：`vite.config.js` 增加 `manualChunks`（`vue-core` / `element-plus` / `vendor`）与 `chunkSizeWarningLimit`，减少单包耦合
- Sprint 3：管理端支持主题模式 `light/dark/system`（跟随系统+手动切换）；电影管理页新增高级筛选（上映区间、评分区间、时长区间、海报条件）并保持状态恢复
- Sprint 3.1：`UserManagement`、`CommentManagement` 同步接入“高级筛选折叠区 + schema 参数构建 + 状态恢复”，与电影管理页保持一致的交互模型
- Sprint 4（运营化）：`Dashboard.vue` 接入 `/api/admin/dashboard/stats`；新增 `AuditLogManagement.vue` + 路由 `/admin/audit-logs`；`admin.js` 新增审计日志查询接口
- Sprint 5（数据导入）：后端新增 `/api/admin/movies/import-template` 与 `/api/admin/movies/import-excel`，支持单 sheet Excel 导入、`-` 空值占位、演员/导演/类型自动补齐与导入后 Neo4j 全量同步

### 4. UI/UX 设计 ✅
- 现代化界面设计
- 响应式布局（适配不同屏幕）
- 卡片悬停效果
- 加载状态展示
- 错误提示
- 统一配色方案
- 海报预览功能
- 评分描述（神作、力荐、推荐等）

## 待开发功能

### 依赖说明
- **收藏、评论（用户侧）**：若已具备表与 API，可继续打磨详情页交互、列表与空态；管理端已有收藏/评论管理页。
- **搜索建议、高级筛选**：可先做前端联想与筛选，后端建议接口为可选。

### 高优先级
- [x] 系统测试与主流程验证（构建级验证见仓库 `docs/SYSTEM_TEST_REPORT.md`；手工清单见 `docs/SMOKE_TESTS.md`）
- [x] 用户侧收藏/评论体验与边界场景（路由守卫恢复登录态、`MovieDetail` 删除评论确认、避免与 axios 拦截器重复报错）

### 中优先级
- [ ] 搜索建议 / 高级筛选（可选后端建议接口）
- [ ] 观影历史
- [ ] 推荐理由展示
- [ ] 性能优化（骨架屏、图片懒加载、虚拟滚动等）

### 低优先级
- [ ] 暗色模式
- [ ] 主题切换
- [ ] 动画与体验优化

## 技术细节

### API 基础地址
- 开发环境: http://localhost:8080
- 生产环境: 通过环境变量配置

### 请求格式
- Content-Type: application/json
- Authorization: Bearer {token}（需要登录的接口）

### 响应格式
```json
{
  "success": true,
  "data": {},
  "message": "",
  "timestamp": 1234567890
}
```

### 组件使用示例
```vue
<template>
  <MovieCard
    :movie="movieData"
    :show-rating="true"
  />
</template>

<script setup>
import MovieCard from '@/components/MovieCard.vue'
</script>
```

### 状态管理使用示例
```javascript
import { useUserStore } from '@/stores/user'
import { useMovieStore } from '@/stores/movie'

const userStore = useUserStore()
const movieStore = useMovieStore()

// 用户登录
await userStore.login(username, password)

// 获取热门电影
const movies = await movieStore.fetchPopularMovies(10)
```

## 注意事项
1. 后端 API 需要运行在 http://localhost:8080
2. 用户 token 存储在 `localStorage.token`；**管理员** token 存储在 `localStorage.adminToken`（勿混用）
3. 所有 API 请求已统一处理错误
4. 路由守卫保护需要登录的页面；`/admin/**`（除登录页）需管理员已登录

## 开发命令
```bash
# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 构建生产版本
npm run build

# 预览生产构建
npm run preview
```

---

**文档版本**: v1.9  
**更新时间**: 2026-04-20  
**说明**: 已同步影片 Excel 导入能力（模板下载 + 可空列占位 + 知识图谱同步）并完成后端编译验证。