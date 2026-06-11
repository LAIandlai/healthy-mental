import request from '@/utils/request';
export function createPostApi(payload) {
    return request.post('/api/post/create', payload);
}
export function getPostListApi(page, size) {
    return request.get('/api/post/list', { params: { page, size } });
}
export function getPostDetailApi(postId) {
    return request.get(`/api/post/${postId}`);
}
//# sourceMappingURL=post.js.map