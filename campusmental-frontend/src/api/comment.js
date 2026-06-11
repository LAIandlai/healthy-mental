import request from '@/utils/request';
export function createCommentApi(postId, content) {
    return request.post('/api/comment/create', { postId, content });
}
export function getCommentListApi(postId, page, size) {
    return request.get(`/api/comment/list/${postId}`, { params: { page, size } });
}
//# sourceMappingURL=comment.js.map