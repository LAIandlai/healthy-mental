import request from '@/utils/request'
import type { PostRankVO, RankVO } from '@/types/rank'

export function getWeekRankApi(topN = 10) {
  return request.get<any, RankVO[]>('/api/rank/week', { params: { topN } })
}

export function getPostRankApi(topN = 10) {
  return request.get<any, PostRankVO[]>('/api/rank/posts', { params: { topN } })
}
