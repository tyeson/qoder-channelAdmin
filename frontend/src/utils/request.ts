import axios from 'axios'
import type { AxiosInstance, AxiosResponse, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken } from './cache'
import router from '@/router'

// 创建 axios 实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 30000
})

// 请求拦截器
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse<ApiResult>) => {
    const res = response.data

    // 判断业务状态码
    if (res.code === 200) {
      return res.data
    }

    // 401 未授权，清除 token 并跳转登录页
    if (res.code === 401) {
      removeToken()
      router.push('/login')
      ElMessage.error(res.message || '登录已过期，请重新登录')
      return Promise.reject(new Error(res.message || '未授权'))
    }

    // 其他错误
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    // HTTP 错误处理
    const message = error.response?.data?.message || error.message || '网络错误'
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

// 封装请求方法
const request = {
  get<T = any>(url: string, params?: object): Promise<T> {
    return service.get(url, { params }) as Promise<T>
  },
  post<T = any>(url: string, data?: object): Promise<T> {
    return service.post(url, data) as Promise<T>
  },
  put<T = any>(url: string, data?: object): Promise<T> {
    return service.put(url, data) as Promise<T>
  },
  delete<T = any>(url: string, params?: object): Promise<T> {
    return service.delete(url, { params }) as Promise<T>
  }
}

export default request
