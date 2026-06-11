import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { parseJwt } from '@/utils/jwt'

const TOKEN_KEY = 'token'
const USER_ID_KEY = 'userId'
const LOGIN_ID_KEY = 'loginId'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem(TOKEN_KEY) ?? '')
  const userId = ref<number | null>(
    localStorage.getItem(USER_ID_KEY) ? Number(localStorage.getItem(USER_ID_KEY)) : null
  )
  const loginId = ref<string>(localStorage.getItem(LOGIN_ID_KEY) ?? '')
  const role = ref<string>('')

  // 初始化时检查 token 是否过期
  if (token.value) {
    const payload = parseJwt(token.value)
    const now = Math.floor(Date.now() / 1000)
    if (payload?.exp && payload.exp < now) {
      // token 已过期，清除
      clearStoredData()
      token.value = ''
      userId.value = null
      loginId.value = ''
    } else {
      role.value = (payload?.role as string) ?? ''
      if (!loginId.value && payload?.loginId) {
        loginId.value = String(payload.loginId)
        localStorage.setItem(LOGIN_ID_KEY, loginId.value)
      }
    }
  }

  const isLoggedIn = computed(() => Boolean(token.value))

  function setUser(newToken: string, fallbackLoginId: string, explicitUserId?: number | null) {
    token.value = newToken
    const payload = parseJwt(newToken)
    const parsedUserIdFromToken = payload?.userId ? Number(payload.userId) : null
    const parsedExplicitUserId =
      typeof explicitUserId === 'number' && !Number.isNaN(explicitUserId) ? explicitUserId : null
    const parsedUserId = parsedExplicitUserId ?? parsedUserIdFromToken
    userId.value = parsedUserId
    loginId.value = payload?.loginId ? String(payload.loginId) : fallbackLoginId
    role.value = payload?.role ? String(payload.role) : ''

    localStorage.setItem(TOKEN_KEY, newToken)
    if (parsedUserId !== null && !Number.isNaN(parsedUserId)) {
      localStorage.setItem(USER_ID_KEY, String(parsedUserId))
    }
    localStorage.setItem(LOGIN_ID_KEY, loginId.value)
  }

  function clearStoredData() {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_ID_KEY)
    localStorage.removeItem(LOGIN_ID_KEY)
  }

  function clearUser() {
    token.value = ''
    userId.value = null
    loginId.value = ''
    role.value = ''
    clearStoredData()
  }

  return {
    token,
    userId,
    loginId,
    role,
    isLoggedIn,
    setUser,
    clearUser
  }
})
