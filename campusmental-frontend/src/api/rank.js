import request from '@/utils/request';
export function getWeekRankApi(topN = 10) {
    return request.get('/api/rank/week', { params: { topN } });
}
//# sourceMappingURL=rank.js.map