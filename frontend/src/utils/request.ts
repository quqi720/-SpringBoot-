import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

// 创建axios实例
const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    const res = response.data
    // 如果返回的是Result对象
    if (res.code !== undefined) {
      if (res.code === 200) {
        return res.data
      } else {
        // 显示具体的错误信息
        const errorMsg = res.message || '请求失败'
        ElMessage.error(errorMsg)
        return Promise.reject(new Error(errorMsg))
      }
    }
    return res
  },
  (error) => {
    if (error.response) {
      const { status, data } = error.response
      // 尝试从后端返回的数据中获取错误信息
      let errorMessage = '请求失败'
      
      if (data && data.message) {
        errorMessage = data.message
      } else if (data && data.error) {
        errorMessage = data.error
      }
      
      switch (status) {
        case 401:
          errorMessage = errorMessage || '登录已过期，请重新登录'
          ElMessage.error(errorMessage)
          const authStore = useAuthStore()
          authStore.logout()
          router.push('/login')
          break
        case 403:
          errorMessage = errorMessage || '没有权限访问'
          ElMessage.error(errorMessage)
          break
        case 404:
          errorMessage = errorMessage || '请求的资源不存在'
          ElMessage.error(errorMessage)
          break
        case 500:
          errorMessage = errorMessage || '服务器内部错误'
          ElMessage.error(errorMessage)
          break
        default:
          ElMessage.error(errorMessage)
      }
    } else if (error.request) {
      ElMessage.error('网络错误，请检查网络连接')
    } else {
      ElMessage.error('请求配置错误: ' + error.message)
    }
    return Promise.reject(error)
  }
)

export default request
