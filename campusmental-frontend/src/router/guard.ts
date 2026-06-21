import type { Router } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { wsService } from '@/utils/ws'

let tokenChecked = false

async function verifyToken(): Promise<boolean> {
  if (tokenChecked) return true
  try {
    const token = localStorage.getItem('token')
    if (!token) return false
    const res = await fetch('/api/user/me', {
      headers: { Authorization: `Bearer ${token}` }
    })
    if (res.ok) {
      tokenChecked = true
      return true
    }
    return false
  } catch {
    return false
  }
}

export function setupRouterGuard(router: Router) {
  router.beforeEach(async (to, _from, next) => {
    const userStore = useUserStore()

    // 公开路由：直接放行
    if (to.path === '/login') {
      if (!userStore.token) {
        next()
        return
      }
      // 有 token 时验证有效性
      const valid = await verifyToken()
      if (valid) {
        next('/')
      } else {
        userStore.clearUser()
        tokenChecked = false
        next()
      }
      return
    }

    // 非公开路由：必须先登录
    if (!userStore.token) {
      next('/login')
      return
    }

    // 首次访问时验证 token 是否有效
    const valid = await verifyToken()
    if (!valid) {
      userStore.clearUser()
      tokenChecked = false
      next('/login')
      return
    }

    // 角色路由守卫
    const counselorRoles = ['counselor', 'admin']
    const isCounselor = counselorRoles.includes(userStore.role)

    if (to.path === '/counselor-appointments' && !isCounselor) {
      next('/counselor')
      return
    }

    if (to.path === '/counselor-slots' && !isCounselor) {
      next('/')
      return
    }

    if (to.path === '/counselor' && isCounselor) {
      next('/counselor-appointments')
      return
    }

    // 咨询师/管理员不需要心理测评功能
    if (to.path === '/assessment' && isCounselor) {
      next('/')
      return
    }

    next()
  })

  router.afterEach((to) => {
    if (to.path !== '/login') {
      wsService.connect()
    }
  })
}
