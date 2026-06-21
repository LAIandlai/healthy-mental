import request from '@/utils/request'

export interface FavoriteToggle {
  favorited: boolean
}

export function toggleFavoriteApi(postId: number) {
  return request.post<any, FavoriteToggle>(`/api/favorite/post/${postId}`)
}

export function getFavoriteStatusApi(postId: number) {
  return request.get<any, boolean>(`/api/favorite/post/${postId}/status`)
}

export function getMyFavoritesApi() {
  return request.get<any, any[]>('/api/favorite/my')
}
