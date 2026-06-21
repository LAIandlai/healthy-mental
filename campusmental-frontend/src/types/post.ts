export interface PostVO {
  id: number
  title: string
  content: string
  authorName: string
  isAnonymous: boolean
  likeCount: number
  commentCount: number
  createTime: string
}

export interface CommentVO {
  id: number
  userName: string
  content: string
  isAnonymous: boolean
  createTime: string
}

export interface AuthorVO {
  userId: number
  nickname: string
  avatar?: string | null
}

export interface PostDetailVO {
  id: number
  title: string
  content: string
  isAnonymous: boolean
  likeCount: number
  commentCount: number
  createTime: string
  author: AuthorVO
  comments?: CommentVO[]
  isFollowed?: boolean
  isFavorited?: boolean
  authorFollowingCount?: number
  authorFollowerCount?: number
}

export interface CreatePostPayload {
  title: string
  content: string
  isAnonymous?: boolean
}
