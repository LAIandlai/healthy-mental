export type AssessmentType = 'SAS' | 'SDS'

export interface AssessmentSubmitPayload {
  type: AssessmentType
  answers: number[]
}

export interface AssessmentResultVO {
  id: number
  type: AssessmentType
  totalScore: number
  result: string
  createTime: string
}
