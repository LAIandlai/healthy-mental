import request from '@/utils/request'

export interface SendCodeResponse {
  code: string
  expireSeconds: number
}

export interface RegisterVerifyHint {
  remainingAttempts?: number
  lockSeconds?: number
}

export function loginApi(studentId: string, password: string) {
  return request.post<any, string>('/api/login', { studentId, password })
}

export function sendRegisterCodeApi(studentId: string) {
  return request.post<any, SendCodeResponse>('/api/register/code', { studentId })
}

export function registerApi(studentId: string, password: string, code: string) {
  return request.post<any, null>('/api/register', { studentId, password, code })
}
