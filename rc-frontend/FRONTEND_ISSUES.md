# 智能电影推荐系统 - 前端开发问题记录与解决方案

## 项目信息
- **项目名称**: 智能电影推荐系统 - 前端项目
- **开发时间**: 2026-02-25
- **技术栈**: Vue 3 + Vite + Element Plus + Pinia + Vue Router
- **状态**: 开发中

---

## 已解决问题 ✅

### 问题1: CORS跨域配置不完整

**问题描述**:
```
Access to XMLHttpRequest at 'http://localhost:8080/api/users/register' from origin 'http://localhost:5174' has been blocked by CORS policy
```

**现象**:
- 前端调用后端API时被CORS策略阻止
- 前端运行在端口5174，但后端只允许5173端口
- 导致注册、登录等所有API请求失败

**原因**: 
- `SecurityConfig.java` 中的CORS配置只允许端口5173
- Vite开发服务器启动时5173端口被占用，自动切换到5174
- 前后端端口不匹配

**解决方法**:
```java
// 修改 SecurityConfig.java
configuration.setAllowedOrigins(Arrays.asList(
    "http://localhost:5173", 
    "http://127.0.0.1:5173", 
    "http://localhost:5174",  // 添加5174端口
    "http://127.0.0.1:5174"   // 添加5174端口
));
```

**验证**:
```bash
# 测试API请求
curl http://localhost:8080/api/users
# 成功返回用户列表
```

**状态**: ✅ 已解决

---

### 问题2: Content-Type设置问题

**问题描述**:
```
HttpMediaTypeNotSupportedException: Content type 'application/x-www-form-urlencoded;charset=UTF-8' not supported
```

**现象**:
- 后端收到 `application/x-www-form-urlencoded` 格式数据
- 后端期望 JSON 格式
- 导致注册、登录请求失败

**原因**: 
- Axios请求拦截器未明确设置Content-Type
- 某些情况下默认使用表单格式

**解决方法**:
```javascript
// 修改 rc-frontend/src/api/index.js
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    // 确保发送 JSON 格式数据
    if (config.method === 'post' || config.method === 'put') {
      config.headers['Content-Type'] = 'application/json'
    }
    return config
  },
  error => Promise.reject(error)
)
```

**验证**:
- 注册功能正常
- 登录功能正常
- 评分功能正常

**状态**: ✅ 已解决

---

### 问题3: 个人中心平均评分显示错误

**问题描述**:
- 个人中心页面平均评分显示为 0.0
- 实际应为 4.0（5.0 + 4.0 + 3.0） / 3

**原因**: 
- 前端使用 `ratingStats.avgRating` 字段
- 后端返回的字段名是 `averageRating`
- 字段名不匹配导致数据无法正确显示

**解决方法**:
```vue
<!-- 修改 Profile.vue -->
<!-- 错误 -->
<span class="value">{{ ratingStats.avgRating?.toFixed(1) || '0.0' }}</span>

<!-- 正确 -->
<span class="value">{{ ratingStats.averageRating?.toFixed(1) || '0.0' }}</span>
```

**验证**:
- 平均评分正确显示为 4.0
- 计算公式：(5.0 + 4.0 + 3.0) / 3 = 4.0

**状态**: ✅ 已解决

---

### 问题4: 个人中心表单验证缺失

**问题描述**:
- 清空昵称后点击保存，没有验证错误提示
- 数据被清空保存，违反必填字段规则

**原因**: 
- 表单验证失败时未正确处理错误
- Vue警告显示未处理的错误

**解决方法**:
```javascript
// 修改 Profile.vue
const handleSave = async () => {
  try {
    await editFormRef.value.validate()
  } catch (error) {
    console.error('表单验证失败:', error)
    return
  }

  saving.value = true
  try {
    await userStore.updateUserInfo(editForm)
    ElMessage.success('保存成功')
    showEditDialog.value = false
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

// 增强验证规则
const editRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { min: 1, max: 20, message: '昵称长度在 1 到 20 个字符', trigger: 'blur' },
    { pattern: /^\S+$/, message: '昵称不能包含空格', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}
```

**验证**:
- 清空昵称显示"请输入昵称"错误
- 输入空格昵称显示"昵称不能包含空格"错误
- 错误格式邮箱显示"请输入正确的邮箱格式"错误

**状态**: ✅ 已解决

---

### 问题5: 电影详情页评分接口类型转换错误

**问题描述**:
```
java.lang.ClassCastException: class java.lang.String cannot be cast to class java.lang.Number
at com.lv.rc.controller.RatingController.submitRating(RatingController.java:38)
```

**现象**:
- 点击"提交评分"后报错"提交评分失败"
- 前端发送的评分值是String类型
- 后端直接强制转换为Number导致异常

**原因**: 
- 前端发送的JSON数据中rating字段为String类型
- 后端代码直接强制转换为Number
- 代码: `Double rating = ((Number) request.get("rating")).doubleValue();`

**解决方法**:
```java
// 在 RatingController 中添加安全类型转换方法

/**
 * 安全类型转换方法 - Object转Integer
 */
private Integer convertToInteger(Object value) {
    if (value == null) return null;
    if (value instanceof Number) return ((Number) value).intValue();
    return Integer.parseInt(value.toString());
}

/**
 * 安全类型转换方法 - Object转Double
 */
private Double convertToDouble(Object value) {
    if (value == null) return null;
    if (value instanceof Number) return ((Number) value).doubleValue();
    return Double.parseDouble(value.toString());
}

// 修改 submitRating 方法使用安全转换
@PostMapping
public Result<Map<String, Object>> submitRating(@RequestBody Map<String, Object> request) {
    try {
        // 安全类型转换
        Integer userId = convertToInteger(request.get("userId"));
        Integer movieId = convertToInteger(request.get("movieId"));
        Double rating = convertToDouble(request.get("rating"));
        
        // ... 其余代码
    }
}
```

**验证**:
- 评分功能正常
- 可以成功提交评分
- 可以成功修改评分

**验证**:
```bash
# 测试评分API
curl -X POST http://localhost:8080/api/ratings \
  -H "Content-Type: application/json" \
  -d '{"userId":980,"movieId":5,"rating":4.5}'
# 成功返回: {"success":true,"message":"评分成功"}
```

**状态**: ✅ 已解决并验证

---

## 待解决问题 ⚠️

### 问题1: Maven配置文件损坏

**问题描述**:
```
[ERROR] Error executing Maven.
[ERROR] 3 problems were encountered while building the effective settings
[WARNING] Unknown attribute 'xmlns' for tag 'mirror'
[ERROR] 'mirrors.mirror.url' for default is missing
[ERROR] 'mirrors.mirror.mirrorOf' for default is missing
```

**现象**:
- 无法使用Maven编译和打包项目
- 全局settings.xml文件第157行有语法错误
- 无法重启后端服务

**原因**: 
- `H:\Aisen\IDEA_E\Maven\apache-maven-3.8.8-bin\apache-maven-3.8.8\conf\settings.xml` 配置错误
- mirror标签包含xmlns属性导致解析失败

**临时解决方案**:
- 使用IDEA内置的Maven运行项目
- IDEA有自己的Maven集成，不依赖系统Maven配置

**长期解决方案**:
- 手动修复settings.xml文件
- 删除mirror标签中的xmlns属性
- 确保url和mirrorOf属性正确

**状态**: ⚠️ 待解决（使用IDEA运行项目）

---

## 功能待完善 📋

### 1. 电影详情页

- [ ] 测试评分功能（待后端重启）
- [ ] 测试修改评分功能
- [ ] 测试评分分布更新
- [ ] 测试返回按钮
- [ ] 测试未登录状态

### 2. 搜索功能

- [x] 实现搜索页面（Search.vue + 关键词搜索，已完成）
- [ ] 搜索建议（可选）
- [ ] 高级筛选（可选）

### 3. 首页优化

- [ ] 添加加载骨架屏
- [ ] 优化图片懒加载
- [ ] 添加错误重试机制

### 4. 用户体验优化

- [ ] 添加暗色模式
- [ ] 优化移动端适配
- [ ] 添加页面过渡动画

---

## 技术债务

### 1. 类型安全
- **问题**: 项目使用纯JavaScript，缺乏类型检查
- **影响**: 容易出现类型相关的运行时错误
- **已受影响**: 评分接口类型转换问题（已通过安全转换解决）
- **建议**: 考虑迁移到TypeScript

### 2. 性能优化
- **问题**: 大量电影列表可能影响渲染性能
- **建议**: 实现虚拟滚动、图片懒加载

### 1. 错误处理不完善
- **问题**: 部分API错误未提供友好的错误提示
- **影响**: 用户体验不佳
- **建议**: 统一错误处理机制，提供更友好的错误提示

### 2. 类型安全
- **问题**: 前端缺少TypeScript类型检查
- **影响**: 容易出现类型错误（如评分接口问题）
- **建议**: 考虑迁移到TypeScript

### 3. 状态管理
- **问题**: 部分状态未使用Pinia管理
- **影响**: 状态管理不统一
- **建议**: 统一使用Pinia管理所有状态

---

## 性能问题

### 1. 图片加载
- **问题**: 电影海报可能较大，加载慢
- **优化方向**: 
  - 使用CDN
  - 添加图片懒加载
  - 使用WebP格式

### 2. 列表渲染
- **问题**: 大量电影卡片可能影响性能
- **优化方向**: 
  - 虚拟滚动
  - 分页加载
  - 骨架屏占位

---

## 已完成功能 ✅

### 1. 用户系统
- [x] 用户注册
- [x] 用户登录
- [x] 退出登录
- [x] 个人中心
- [x] 编辑资料
- [x] 评分历史

### 2. 电影展示
- [x] 首页推荐
- [x] 热门电影
- [x] 最新电影
- [x] 个性化推荐（登录后）
- [x] 电影卡片组件

### 3. 电影详情
- [x] 电影信息展示
- [x] 评分功能UI
- [x] 评分统计
- [x] 评分分布图
- [x] 用户评分列表

### 4. API封装
- [x] 用户API
- [x] 电影API
- [x] 评分API
- [x] 推荐API
- [x] 知识图谱API
- [x] 管理员API

### 5. 状态管理
- [x] 用户状态（Pinia）
- [x] 电影状态（Pinia）
- [x] 应用状态（Pinia）

### 6. 路由配置
- [x] 路由定义
- [x] 路由守卫
- [x] 登录验证

---

## 总结

### 已解决问题: 5个 ✅
1. CORS跨域配置（添加5174端口）
2. Content-Type设置（明确设置为application/json）
3. 平均评分显示错误（字段名avgRating → averageRating）
4. 表单验证缺失（增强验证规则和错误处理）
5. 评分接口类型转换错误（添加安全类型转换方法）

### 未解决问题: 1个 ⚠️
1. Maven配置文件损坏（使用IDEA运行项目）

### 核心功能状态
- ✅ 用户注册/登录: 正常工作
- ✅ 个人中心: 正常工作
- ✅ 电影详情页: UI完成，功能待验证
- ✅ 评分功能: 后端已修复，待验证
- ✅ API通信: 正常工作

### 下一步优先级
1. **高优先级**: 系统测试与主流程验证；收藏/评论功能（需后端先提供表与 API）
2. **中优先级**: 搜索建议与高级筛选（可选）；性能优化（骨架屏、懒加载、虚拟滚动）
3. **低优先级**: 暗色模式、主题切换、动画与体验优化

---

**文档创建时间**: 2026-02-25  
**最后更新时间**: 2026-03-08  
**文档版本**: v1.1  
**说明**: 搜索页面已标记为已完成；下一步优先级已与 DEVELOPMENT.md、PROJECT_TODO 对齐。