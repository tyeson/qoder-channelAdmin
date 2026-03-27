import type { Router } from 'vue-router'
import { useUserStore } from '@/stores/modules/user'

const whiteList = ['/login']

export function setupPermissionGuard(router: Router) {
  router.beforeEach((to, _from, next) => {
    const userStore = useUserStore()

    if (userStore.token) {
      if (to.path === '/login') {
        next({ path: '/' })
      } else {
        next()
      }
    } else {
      if (whiteList.includes(to.path)) {
        next()
      } else {
        next(`/login?redirect=${to.path}`)
      }
    }
  })
}
