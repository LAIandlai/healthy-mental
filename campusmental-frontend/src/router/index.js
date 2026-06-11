import { createRouter, createWebHistory } from 'vue-router';
import { setupRouterGuard } from '@/router/guard';
const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/login',
            name: 'login',
            component: () => import('@/views/LoginView.vue')
        },
        {
            path: '/',
            component: () => import('@/views/LayoutView.vue'),
            children: [
                {
                    path: '',
                    name: 'home',
                    component: () => import('@/views/HomeView.vue')
                },
                {
                    path: '/post/:id',
                    name: 'post-detail',
                    component: () => import('@/views/PostDetailView.vue')
                },
                {
                    path: '/assessment',
                    name: 'assessment',
                    component: () => import('@/views/AssessmentView.vue')
                },
                {
                    path: '/rank',
                    name: 'rank',
                    component: () => import('@/views/RankView.vue')
                },
                {
                    path: '/counselor',
                    name: 'counselor',
                    component: () => import('@/views/CounselorView.vue')
                },
                {
                    path: '/profile',
                    name: 'profile',
                    component: () => import('@/views/ProfileView.vue')
                }
            ]
        }
    ]
});
setupRouterGuard(router);
export default router;
//# sourceMappingURL=index.js.map