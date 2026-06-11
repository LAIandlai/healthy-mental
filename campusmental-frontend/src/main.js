import { createApp } from 'vue';
import { createPinia } from 'pinia';
import ElementPlus from 'element-plus';
import zhCn from 'element-plus/es/locale/lang/zh-cn';
import 'element-plus/dist/index.css';
import App from './App.vue';
import router from './router';
import './assets/main.css';
import { useUserStore } from '@/stores/user';
import { wsService } from '@/utils/ws';
const app = createApp(App);
const pinia = createPinia();
app.use(pinia);
app.use(router);
app.use(ElementPlus, { locale: zhCn });
const userStore = useUserStore();
if (userStore.token) {
    wsService.connect();
}
app.mount('#app');
//# sourceMappingURL=main.js.map