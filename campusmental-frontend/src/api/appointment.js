import request from '@/utils/request';
export function reserveAppointmentApi(userId, slotId) {
    return request.post('/api/appointment/reserve', { userId, slotId });
}
export function updateAppointmentStatusApi(appointmentId, status) {
    return request.put('/api/appointment/status', { appointmentId, status });
}
export function getMyAppointmentsApi() {
    return request.get('/api/appointment/my');
}
//# sourceMappingURL=appointment.js.map