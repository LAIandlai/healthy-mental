import request from '@/utils/request';
export function websocketTestApi(userId, message) {
    return request.post('/api/websocket/test', null, { params: { userId, message } });
}
//# sourceMappingURL=websocket.js.map