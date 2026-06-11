import { useUserStore } from '@/stores/user';
import { wsService } from '@/utils/ws';
export function setupRouterGuard(router) {
    router.beforeEach((to, _from, next) => {
        const userStore = useUserStore();
        if (to.path !== '/login' && !userStore.token) {
            next('/login');
            return;
        }
        if (to.path === '/login' && userStore.token) {
            next('/');
            return;
        }
        next();
    });
    router.afterEach((to) => {
        if (to.path !== '/login') {
            wsService.connect();
        }
    });
}
//# sourceMappingURL=guard.js.map