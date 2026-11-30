import axios, { AxiosError, AxiosRequestConfig, AxiosResponse } from 'axios'
import { message } from 'ant-design-vue'
import { tokenStorage, userStorage } from '@/utils/storage'

export interface ApiResponse<T = unknown> {
  success: boolean
  message?: string
  data?: T
  error?: string
}

interface RequestConfig extends AxiosRequestConfig {
  silent?: boolean
}

const baseURL = import.meta.env.VITE_API_BASE || '/api'

const instance = axios.create({
  baseURL,
  timeout: 15000
})

instance.interceptors.request.use(config => {
  const token = tokenStorage.get()
  if (token) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token}`
  }

  // 特定业务头：儿童援助管理员接口需要 Admin-Name
  const url = config.url || ''
  const user = userStorage.get<{ id?: number; realName?: string; nickname?: string }>()
  if (/\/children-assistance\/admin\//.test(url) && user) {
    config.headers = config.headers || {}
    config.headers['Admin-Name'] = user.realName || user.nickname || '管理员'
  }
  // 反馈管理接口需要 Admin-Id
  if (/\/feedback\//.test(url) && user?.id) {
    config.headers = config.headers || {}
    config.headers['Admin-Id'] = String(user.id)
  }
  // 其他业务接口若后端按 User-Id 识别，也一并下发
  if (user?.id) {
    config.headers = config.headers || {}
    config.headers['User-Id'] = String(user.id)
  }

  if (import.meta.env.DEV) {
    // 开发环境输出请求日志
    // eslint-disable-next-line no-console
    console.debug('[api →]', config.method, config.url, config.url?.startsWith('/admin/account/') ? undefined : config.params || config.data)
  }
  return config
})

instance.interceptors.response.use(
  (response: AxiosResponse<ApiResponse>) => {
    const body = response.data
    if (import.meta.env.DEV) {
      // eslint-disable-next-line no-console
      console.debug('[api ←]', response.config.url)
    }
    if (body && typeof body === 'object' && 'success' in body) {
      if (body.success) {
        return body.data as never
      }
      const errMsg = body.error || body.message || '请求失败'
      if (!(response.config as RequestConfig).silent) message.error(errMsg)
      return Promise.reject(new Error(errMsg))
    }
    return body as never
  },
  (error: AxiosError<ApiResponse>) => {
    const status = error.response?.status
    if (status === 401) {
      tokenStorage.clear()
      userStorage.clear()
      message.warning('登录已过期，请重新登录')
      if (!location.pathname.startsWith('/login')) {
        const redirect = location.pathname + location.search + location.hash
        location.replace('/login?redirect=' + encodeURIComponent(redirect))
      }
      return Promise.reject(error)
    }
    const msg =
      error.response?.data?.error ||
      error.response?.data?.message ||
      error.message ||
      '网络异常'
    if (!(error.config as RequestConfig | undefined)?.silent) message.error(msg)
    return Promise.reject(error)
  }
)

export function request<T = unknown>(config: RequestConfig): Promise<T> {
  // The response interceptor above unwraps the API payload. 
  return instance.request<unknown, unknown>(config) as Promise<T>
}

export default instance
