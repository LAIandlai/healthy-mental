import request from '@/utils/request';
export function submitAssessmentApi(payload) {
    return request.post('/api/assessment/submit', payload);
}
export function getAssessmentHistoryApi() {
    return request.get('/api/assessment/history');
}
//# sourceMappingURL=assessment.js.map