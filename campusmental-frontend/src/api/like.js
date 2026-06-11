import request from '@/utils/request';
export function toggleLikeApi(postId) {
    return request.post(`/api/like/post/${postId}`);
}
export function getLikeStatusApi(postId) {
    return request.get(`/api/like/post/${postId}/status`);
}
//# sourceMappingURL=like.js.map