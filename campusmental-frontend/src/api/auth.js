import request from '@/utils/request';
export function loginApi(studentId, password) {
    return request.post('/api/login', { studentId, password });
}
export function sendRegisterCodeApi(studentId) {
    return request.post('/api/register/code', { studentId });
}
export function registerApi(studentId, password, code) {
    return request.post('/api/register', { studentId, password, code });
}
//# sourceMappingURL=auth.js.map