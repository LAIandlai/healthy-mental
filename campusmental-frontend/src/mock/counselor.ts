// TODO: 对接后端 GET /api/counselor/list
// TODO: 对接后端 GET /api/counselor/slot/list?counselorId=
// TODO: 对接后端 GET /api/appointment/my
import type { AppointmentItem, Counselor, CounselorSlot } from '@/types/appointment'

export const mockCounselors: Counselor[] = [
  {
    id: 1,
    name: '林晨',
    title: '国家二级心理咨询师',
    avatar: 'https://dummyimage.com/120x120/cfe8ff/333333&text=%E6%9E%97',
    description: '擅长学业压力、人际关系与情绪疏导，咨询风格温和。'
  },
  {
    id: 2,
    name: '周岚',
    title: '高校心理健康讲师',
    avatar: 'https://dummyimage.com/120x120/e8f8d6/333333&text=%E5%91%A8',
    description: '专注焦虑管理与自我认知提升，帮助建立稳定心理韧性。'
  }
]

export const mockSlots: CounselorSlot[] = [
  {
    id: 1,
    counselorId: 1,
    slotDate: '2026-04-15',
    startTime: '09:00',
    endTime: '10:00',
    maxCount: 1,
    reservedCount: 0
  },
  {
    id: 2,
    counselorId: 2,
    slotDate: '2026-04-15',
    startTime: '14:00',
    endTime: '15:00',
    maxCount: 1,
    reservedCount: 0
  }
]

export const mockAppointments: AppointmentItem[] = [
  {
    id: 90001,
    userId: 10001,
    slotId: 1,
    orderNo: 'AP202604140001',
    status: 0,
    createTime: '2026-04-14 09:20:00'
  },
  {
    id: 90002,
    userId: 10001,
    slotId: 2,
    orderNo: 'AP202604140002',
    status: 1,
    createTime: '2026-04-14 09:40:00'
  }
]
