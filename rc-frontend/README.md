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
├── api/           # API接口封装
├── assets/        # 静态资源
├── components/    # 公共组件
├── router/        # 路由配置
├── stores/        # Pinia状态管理
├── utils/         # 工具函数
├── views/         # 页面组件
├── App.vue        # 根组件
└── main.js        # 入口文件
```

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

## 后端API
后端服务运行在 http://localhost:8080

## 配置说明
- `.env.development` - 开发环境配置
- `.env.production` - 生产环境配置
- `vite.config.js` - Vite构建配置