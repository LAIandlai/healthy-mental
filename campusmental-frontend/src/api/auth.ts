import request from '@/utils/request'

export interface SendCodeResponse {
  code: string
  expireSeconds: number
}

export interface RegisterVerifyHint {
  remainingAttempts?: number
  lockSeconds?: number
}

export function loginApi(userId: string, password: string) {
  return request.post<any, string>('/api/login', { userId, password })
}

export function sendRegisterCodeApi(userId: string) {
  return request.post<any, SendCodeResponse>('/api/register/code', { userId })
}

export function registerApi(userId: string, password: string, code: string, role?: string) {
  return request.post<any, null>('/api/register', { userId, password, code, role: role || 'student' })
}
