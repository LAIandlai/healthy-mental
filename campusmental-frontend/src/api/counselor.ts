import request from '@/utils/request'
import type { Counselor, CounselorSlot } from '@/types/appointment'

export function getCounselorListApi() {
  return request.get<any, Counselor[]>('/api/counselor/list')
}

export function getCounselorSlotListApi(counselorId: number) {
  return request.get<any, CounselorSlot[]>('/api/counselor/slot/list', { params: { counselorId } })
}
