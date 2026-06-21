export interface Counselor {
  id: number
  name: string
  title: string
  avatar: string
  description: string
}

export interface CounselorSlot {
  id: number
  counselorId: number
  slotDate: string
  startTime: string
  endTime: string
  maxCount: number
  reservedCount: number
}

export interface AppointmentItem {
  id: number
  userId: number
  slotId: number
  orderNo: string
  status: number
  createTime: string
  counselorId?: number
  counselorName?: string
  slotDate?: string
  startTime?: string
  endTime?: string
}

/** 创建/更新时段请求体 */
export interface CounselorSlotDTO {
  id?: number
  slotDate: string
  startTime: string
  endTime: string
  maxCount: number
}

/**
 * 咨询师端查看所有预约（含学生信息）
 */
export interface AllAppointmentItem {
  id: number
  userId: number
  slotId: number
  orderNo: string
  status: number
  // 学生信息
  userLoginId: string
  studentName: string
  // 咨询师信息
  counselorId: number
  counselorName: string
  // 时段信息
  slotDate: string
  startTime: string
  endTime: string
  createTime: string
}
