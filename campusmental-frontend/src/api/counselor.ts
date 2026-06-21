import request from '@/utils/request'
import type { Counselor, CounselorSlot, CounselorSlotDTO } from '@/types/appointment'

export function getCounselorListApi() {
  return request.get<any, Counselor[]>('/api/counselor/list')
}

export function getCounselorSlotListApi(counselorId: number) {
  return request.get<any, CounselorSlot[]>('/api/counselor/slot/list', { params: { counselorId } })
}

// ==================== 咨询师自我管理 ====================

/** 获取当前登录咨询师档案 */
export function getMyCounselorInfoApi() {
  return request.get<any, Counselor>('/api/counselor/me')
}

/** 获取当前咨询师的所有时段 */
export function getMyCounselorSlotsApi() {
  return request.get<any, CounselorSlot[]>('/api/counselor/my-slots')
}

/** 创建新时段 */
export function createCounselorSlotApi(data: CounselorSlotDTO) {
  return request.post<any, CounselorSlot>('/api/counselor/slot/create', data)
}

/** 更新时段 */
export function updateCounselorSlotApi(data: CounselorSlotDTO) {
  return request.put<any, CounselorSlot>('/api/counselor/slot/update', data)
}

/** 删除时段 */
export function deleteCounselorSlotApi(slotId: number) {
  return request.delete<any, null>(`/api/counselor/slot/${slotId}`)
}
