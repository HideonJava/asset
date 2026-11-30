import axios, {
  type AxiosInstance,
  type AxiosRequestConfig,
  type AxiosResponse,
  type InternalAxiosRequestConfig,
} from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import type { ApiResult } from '@/types/common'

const TOKEN_KEY = 'asset_token'

export function getToken(): string {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token)
}

export function clearToken(): void {
  localStorage.removeItem(TOKEN_KEY)
}

const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1',
  timeout: 30000,
})

service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error: unknown) => Promise.reject(error),
)

let redirecting = false

service.interceptors.response.use(
  (response: AxiosResponse<ApiResult>) => {
    const res = response.data
    if (res.code === 0 || res.code === 200) {
      return response
    }
    if (res.code === 401) {
      handleUnauthorized()
      return Promise.reject(new Error(res.message || '未登录或登录已过期'))
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error: unknown) => {
    if (axios.isAxiosError(error)) {
      const status = error.response?.status
      if (status === 401) {
        handleUnauthorized()
        return Promise.reject(error)
      }
      const msg =
        (error.response?.data as ApiResult | undefined)?.message ||
        error.message ||
        '网络异常'
      ElMessage.error(msg)
    } else {
      ElMessage.error('网络异常')
    }
    return Promise.reject(error)
  },
)

function handleUnauthorized(): void {
  if (redirecting) return
  redirecting = true
  clearToken()
  ElMessage.warning('登录已过期，请重新登录')
  const current = router.currentRoute.value.fullPath
  router
    .replace({ path: '/login', query: { redirect: current === '/login' ? undefined : current } })
    .finally(() => {
      setTimeout(() => {
        redirecting = false
      }, 1000)
    })
}

export function request<T>(config: AxiosRequestConfig): Promise<T> {
  return service.request<ApiResult<T>>(config).then((res) => res.data.data)
}

export function get<T>(url: string, params?: object, config?: AxiosRequestConfig): Promise<T> {
  return request<T>({ ...config, url, method: 'GET', params })
}

export function post<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
  return request<T>({ ...config, url, method: 'POST', data })
}

export function put<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
  return request<T>({ ...config, url, method: 'PUT', data })
}

export function del<T>(url: string, data?: unknown, config?: AxiosRequestConfig): Promise<T> {
  return request<T>({ ...config, url, method: 'DELETE', data })
}

export default service
