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
