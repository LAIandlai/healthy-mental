import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { useUserStore } from '@/stores/user'
import type { ApiResult } from '@/types/common'
import { logout } from '@/utils/auth'

const TOKEN_KEY = 'token'
type ApiRequestError = Error & { code?: number; data?: unknown }

const request = axios.create({
  baseURL: '',
  timeout: 10000
})

request.interceptors.request.use((config) => {
  const isPublicApi =
    config.url?.includes('/api/login') ||
    config.url?.includes('/api/register')
  const tokenFromStore = useUserStore().token
  const token = tokenFromStore || localStorage.getItem(TOKEN_KEY) || ''
  if (!isPublicApi && token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const result = response.data as ApiResult<unknown>
    if (typeof result?.code === 'number') {
      if (result.code !== 200) {
        ElMessage.error(result.message || '请求失败')
        const apiError = new Error(result.message || '请求失败') as ApiRequestError
        apiError.code = result.code
        apiError.data = result.data
        return Promise.reject(apiError)
      }
      return result.data
    }
    return response.data
  },
  (error) => {
    if (error.response?.status === 401) {
      ElMessage.error('登录状态已失效，请重新登录')
      logout()
      router.push('/login')
    } else {
      ElMessage.error(error?.response?.data?.message || error.message || '网络异常')
    }
    return Promise.reject(error)
  }
)

export default request
