import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { setupPermissionGuard } from './guards/permission'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/layouts/AuthLayout/index.vue'),
    children: [
      {
        path: '',
        component: () => import('@/pages/login/index.vue')
      }
    ]
  },
  {
    path: '/',
    name: 'Root',
    component: () => import('@/layouts/DefaultLayout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/pages/dashboard/index.vue'),
        meta: { title: '首页' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

setupPermissionGuard(router)

export default router
