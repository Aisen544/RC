import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 10000
})

// 请求拦截器：管理端接口使用 adminToken，其余使用用户 token，避免两套会话互相覆盖
request.interceptors.request.use(
  config => {
    const url = config.url || ''
    const isAdminApi =
      url.startsWith('/api/admin') && !url.startsWith('/api/admin/login')
    const token = isAdminApi
      ? localStorage.getItem('adminToken')
      : localStorage.getItem('token')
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

// 响应拦截器
request.interceptors.response.use(
  response => {
    const { success, data, message } = response.data
    if (success) {
      return data
    } else {
      ElMessage.error(message || '请求失败')
      return Promise.reject(new Error(message))
    }
  },
  error => {
    const status = error?.response?.status
    const url = error?.config?.url || ''
    const isAdminApi =
      typeof url === 'string' &&
      url.startsWith('/api/admin') &&
      !url.startsWith('/api/admin/login')
    if (status === 401 && isAdminApi) {
      localStorage.removeItem('adminToken')
      localStorage.removeItem('adminUserInfo')
      if (window.location.pathname.startsWith('/admin')) {
        const red = encodeURIComponent(window.location.pathname + window.location.search)
        window.location.href = `/admin/login?redirect=${red}`
        return Promise.reject(error)
      }
    }
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request