import request from '@/utils/request'

export function toggleLikeApi(postId: number) {
  return request.post<any, null>(`/api/like/post/${postId}`)
}

export function getLikeStatusApi(postId: number) {
  return request.get<any, boolean>(`/api/like/post/${postId}/status`)
}
