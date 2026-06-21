export interface RankVO {
  userId: number
  nickname: string
  likeCount: number
}

export interface PostRankVO {
  postId: number
  title: string
  authorName: string
  isAnonymous: boolean
  likeCount: number
  commentCount: number
  createTime: string
}
