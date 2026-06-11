import request from '@/utils/request'
import type { RankVO } from '@/types/rank'

export function getWeekRankApi(topN = 10) {
  return request.get<any, RankVO[]>('/api/rank/week', { params: { topN } })
}
