import { useUserStore } from '@/stores/user';
import { wsService } from '@/utils/ws';
export function logout() {
    const userStore = useUserStore();
    userStore.clearUser();
    wsService.disconnect();
}
//# sourceMappingURL=auth.js.map