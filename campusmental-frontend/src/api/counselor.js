import request from '@/utils/request';
export function getCounselorListApi() {
    return request.get('/api/counselor/list');
}
export function getCounselorSlotListApi(counselorId) {
    return request.get('/api/counselor/slot/list', { params: { counselorId } });
}
//# sourceMappingURL=counselor.js.map