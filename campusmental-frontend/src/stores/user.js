import { defineStore } from 'pinia';
import { computed, ref } from 'vue';
import { parseJwt } from '@/utils/jwt';
const TOKEN_KEY = 'token';
const USER_ID_KEY = 'userId';
const STUDENT_ID_KEY = 'studentId';
export const useUserStore = defineStore('user', () => {
    const token = ref(localStorage.getItem(TOKEN_KEY) ?? '');
    const userId = ref(localStorage.getItem(USER_ID_KEY) ? Number(localStorage.getItem(USER_ID_KEY)) : null);
    const studentId = ref(localStorage.getItem(STUDENT_ID_KEY) ?? '');
    const role = ref('');
    if (token.value) {
        const payload = parseJwt(token.value);
        role.value = payload?.role ?? '';
        if (!studentId.value && payload?.studentId) {
            studentId.value = String(payload.studentId);
            localStorage.setItem(STUDENT_ID_KEY, studentId.value);
        }
    }
    const isLoggedIn = computed(() => Boolean(token.value));
    function setUser(newToken, fallbackStudentId, explicitUserId) {
        token.value = newToken;
        const payload = parseJwt(newToken);
        const parsedUserIdFromToken = payload?.userId ? Number(payload.userId) : null;
        const parsedExplicitUserId = typeof explicitUserId === 'number' && !Number.isNaN(explicitUserId) ? explicitUserId : null;
        const parsedUserId = parsedExplicitUserId ?? parsedUserIdFromToken;
        userId.value = parsedUserId;
        studentId.value = payload?.studentId ? String(payload.studentId) : fallbackStudentId;
        role.value = payload?.role ? String(payload.role) : '';
        localStorage.setItem(TOKEN_KEY, newToken);
        if (parsedUserId !== null && !Number.isNaN(parsedUserId)) {
            localStorage.setItem(USER_ID_KEY, String(parsedUserId));
        }
        localStorage.setItem(STUDENT_ID_KEY, studentId.value);
    }
    function clearUser() {
        token.value = '';
        userId.value = null;
        studentId.value = '';
        role.value = '';
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_ID_KEY);
        localStorage.removeItem(STUDENT_ID_KEY);
    }
    return {
        token,
        userId,
        studentId,
        role,
        isLoggedIn,
        setUser,
        clearUser
    };
});
//# sourceMappingURL=user.js.map