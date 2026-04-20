# 智能电影推荐系统 - 前端项目

## 项目简介
基于 Vue 3 + Element Plus 的智能电影推荐系统前端应用。

## 技术栈
- Vue 3.4.0
- Element Plus 2.5.0
- Vite 5.0.0
- Pinia 2.1.0
- Vue Router 4.2.0
- Axios 1.6.0

## 安装依赖
```bash
cd rc-frontend
npm install
```

## 开发运行
```bash
npm run dev
```
访问 http://localhost:5173

## 构建生产版本
```bash
npm run build
```

## 项目结构
```
src/
├── api/           # API接口封装（含 admin.js 管理端专用）
├── assets/        # 静态资源
├── components/    # 公共组件
├── composables/   # 组合式函数（如 useAdminPagedList）
├── router/        # 路由配置
├── stores/        # Pinia状态管理（user、admin 等）
├── utils/         # 工具函数（含 adminFormat 等）
├── views/         # 页面组件（含 views/admin 管理后台）
├── App.vue        # 根组件
└── main.js        # 入口文件
```

## 管理后台（/admin）

- 访问路径：`/admin/login` 登录后进入 `/admin`（需后端账号 `role=ADMIN`）。
- 管理端请求使用 **`localStorage.adminToken`**（与前台用户 `token` 分离）；`api/index.js` 中对 `/api/admin/**`（除登录）自动附加 Bearer。
- 主要页面：系统首页、用户管理、**影片管理**、类型/导演/演员、评论/评分/收藏管理等（见 `src/views/admin/`、`src/router/index.js`）。
- 影片写操作管理端统一调用 **`/api/admin/movies`**（列表分页亦为该前缀），详见根目录 `README.md` 管理后台 API 说明。

更细的前端开发说明见 [DEVELOPMENT.md](DEVELOPMENT.md)。

## 答辩演示建议路径
1. `npm run dev` → 打开首页  
2. 注册/登录 → 在多部影片详情页 **评分**  
3. 返回首页查看 **「为你推荐」**（调用 `GET /api/recommendations/user/{userId}`，见 `src/views/Home.vue`）  
4. 可选：用 Swagger/浏览器分别请求 ItemCF、图谱单路接口与混合结果对比  

## 功能特性
- 首页推荐展示（热门、新片、个性化）
- 电影详情页
- 电影搜索
- 用户登录/注册
- 个人中心
- 用户评分
- 管理后台（管理员）：登录与路由守卫、用户/影片/类型/导演/演员/评分/收藏/评论等管理页

## 后端API
后端服务运行在 http://localhost:8080

## 配置说明
- `.env.development` - 开发环境配置
- `.env.production` - 生产环境配置
- `vite.config.js` - Vite构建配置