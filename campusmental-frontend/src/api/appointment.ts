import request from '@/utils/request'
import type { AppointmentItem } from '@/types/appointment'

export function reserveAppointmentApi(userId: number, slotId: number) {
  return request.post<any, unknown>('/api/appointment/reserve', { userId, slotId })
}

export function updateAppointmentStatusApi(appointmentId: number, status: number) {
  return request.put<any, unknown>('/api/appointment/status', { appointmentId, status })
}

export function getMyAppointmentsApi() {
  return request.get<any, AppointmentItem[]>('/api/appointment/my')
}
