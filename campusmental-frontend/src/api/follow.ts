import request from '@/utils/request'

export interface FollowStatus {
  followed: boolean
  followerCount: number
}

export interface FollowCount {
  followingCount: number
  followerCount: number
}

export function toggleFollowApi(userId: number) {
  return request.post<any, FollowStatus>(`/api/follow/user/${userId}`)
}

export function getFollowStatusApi(userId: number) {
  return request.get<any, boolean>(`/api/follow/user/${userId}/status`)
}

export function getMyFollowingApi() {
  return request.get<any, any[]>('/api/follow/my/following')
}

export function getMyFollowersApi() {
  return request.get<any, any[]>('/api/follow/my/followers')
}

export function getFollowCountApi(userId: number) {
  return request.get<any, FollowCount>(`/api/follow/user/${userId}/count`)
}
