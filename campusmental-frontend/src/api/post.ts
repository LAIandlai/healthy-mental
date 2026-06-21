import request from '@/utils/request'
import type { PageData } from '@/types/common'
import type { CreatePostPayload, PostDetailVO, PostVO } from '@/types/post'

export function createPostApi(payload: CreatePostPayload) {
  return request.post<any, PostVO>('/api/post/create', payload)
}

export function getPostListApi(page: number, size: number) {
  return request.get<any, PageData<PostVO>>('/api/post/list', { params: { page, size } })
}

export function getPostDetailApi(postId: number) {
  return request.get<any, PostDetailVO>(`/api/post/${postId}`)
}

export function getMyPostsApi(page: number, size: number) {
  return request.get<any, PageData<PostVO>>('/api/post/my/list', { params: { page, size } })
}
