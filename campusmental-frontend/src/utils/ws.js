import { ElNotification } from 'element-plus';
import { useUserStore } from '@/stores/user';
class WsService {
    constructor() {
        this.socket = null;
    }
    connect() {
        const userStore = useUserStore();
        if (!userStore.token || this.socket) {
            return;
        }
        const wsUrl = `ws://localhost:8081/ws?token=${encodeURIComponent(userStore.token)}`;
        this.socket = new WebSocket(wsUrl);
        this.socket.onmessage = (event) => {
            ElNotification({
                title: '新消息',
                message: event.data,
                type: 'info'
            });
        };
        this.socket.onclose = () => {
            this.socket = null;
        };
        this.socket.onerror = () => {
            ElNotification({
                title: 'WebSocket',
                message: '连接异常，请稍后重试',
                type: 'warning'
            });
        };
    }
    disconnect() {
        if (this.socket) {
            this.socket.close();
            this.socket = null;
        }
    }
}
export const wsService = new WsService();
//# sourceMappingURL=ws.js.map