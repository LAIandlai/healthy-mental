import request from '@/utils/request'
import type { PageData } from '@/types/common'
import type { CommentVO } from '@/types/post'

export function createCommentApi(postId: number, content: string) {
  return request.post<any, CommentVO>('/api/comment/create', { postId, content })
}

export function getCommentListApi(postId: number, page: number, size: number) {
  return request.get<any, PageData<CommentVO>>(`/api/comment/list/${postId}`, { params: { page, size } })
}
