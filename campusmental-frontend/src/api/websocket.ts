import request from '@/utils/request'

export function websocketTestApi(userId: number, message: string) {
  return request.post<any, unknown>('/api/websocket/test', null, { params: { userId, message } })
}
