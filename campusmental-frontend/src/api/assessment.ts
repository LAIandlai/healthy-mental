import request from '@/utils/request'
import type { AssessmentResultVO, AssessmentSubmitPayload } from '@/types/assessment'

export function submitAssessmentApi(payload: AssessmentSubmitPayload) {
  return request.post<any, AssessmentResultVO>('/api/assessment/submit', payload)
}

export function getAssessmentHistoryApi() {
  return request.get<any, AssessmentResultVO[]>('/api/assessment/history')
}
