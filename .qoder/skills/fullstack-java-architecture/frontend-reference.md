# 前端参考文档 (Vite + Vue3)

## 完整目录结构

```
frontend/
├── package.json
├── vite.config.ts
├── tsconfig.json
├── index.html
│
├── public/                                  # 静态资源（不经过 Vite 处理）
│   ├── favicon.ico
│   └── assets/
│
├── src/
│   ├── api/                                 # API 接口管理
│   │   ├── modules/                         # 按业务模块组织
│   │   │   ├── user.ts
│   │   │   ├── system.ts
│   │   │   └── index.ts
│   │   ├── interceptors/                    # 请求/响应拦截器
│   │   │   ├── request.ts
│   │   │   └── response.ts
│   │   └── index.ts
│   │
│   ├── assets/                              # 需要构建处理的资源
│   │   ├── images/
│   │   ├── icons/
│   │   └── styles/
│   │       ├── variables.scss
│   │       ├── mixins.scss
│   │       └── global.scss
│   │
│   ├── components/
│   │   ├── common/                          # 通用可复用组件
│   │   │   ├── BaseButton/
│   │   │   ├── BaseTable/
│   │   │   ├── BaseForm/
│   │   │   └── index.ts
│   │   ├── business/                        # 业务领域组件
│   │   │   ├── UserSelect/
│   │   │   ├── DataTable/
│   │   │   └── index.ts
│   │   └── index.ts
│   │
│   ├── composables/                         # Vue3 组合函数
│   │   ├── useAuth.ts
│   │   ├── usePermission.ts
│   │   ├── useTable.ts
│   │   └── index.ts
│   │
│   ├── directives/                          # 自定义指令
│   │   ├── permission.ts
│   │   ├── debounce.ts
│   │   └── index.ts
│   │
│   ├── layouts/                             # 布局组件
│   │   ├── DefaultLayout/
│   │   │   ├── index.vue
│   │   │   ├── components/
│   │   │   │   ├── Sidebar.vue
│   │   │   │   ├── Header.vue
│   │   │   │   └── index.ts
│   │   │   └── composables/
│   │   ├── AuthLayout/
│   │   └── index.ts
│   │
│   ├── locales/                             # 国际化
│   │   ├── zh-CN/
│   │   │   ├── common.ts
│   │   │   ├── menu.ts
│   │   │   └── index.ts
│   │   ├── en-US/
│   │   └── index.ts
│   │
│   ├── pages/                               # 页面组件（按路由组织）
│   │   ├── login/
│   │   │   └── index.vue
│   │   ├── dashboard/
│   │   │   ├── index.vue
│   │   │   └── components/
│   │   ├── system/
│   │   │   ├── user/
│   │   │   │   ├── index.vue
│   │   │   │   ├── components/
│   │   │   │   └── composables/
│   │   │   ├── role/
│   │   │   └── menu/
│   │   └── index.ts
│   │
│   ├── router/
│   │   ├── modules/                         # 路由模块
│   │   │   ├── system.ts
│   │   │   └── index.ts
│   │   ├── guards/                          # 路由守卫
│   │   │   ├── permission.ts
│   │   │   └── index.ts
│   │   └── index.ts
│   │
│   ├── stores/                              # Pinia 状态管理
│   │   ├── modules/
│   │   │   ├── user.ts
│   │   │   ├── app.ts
│   │   │   ├── permission.ts
│   │   │   └── index.ts
│   │   └── index.ts
│   │
│   ├── types/                               # TypeScript 类型定义
│   │   ├── api.d.ts
│   │   ├── global.d.ts
│   │   ├── user.d.ts
│   │   └── index.ts
│   │
│   ├── utils/
│   │   ├── cache.ts                         # LocalStorage/SessionStorage 封装
│   │   ├── request.ts                       # Axios 实例与配置
│   │   ├── validate.ts                      # 表单校验规则
│   │   ├── format.ts                        # 日期/数字格式化
│   │   ├── crypto.ts                        # 加密工具
│   │   └── index.ts
│   │
│   ├── App.vue
│   ├── main.ts
│   └── vite-env.d.ts
│
├── .env                                     # 基础环境变量
├── .env.development
├── .env.production
├── .env.staging
├── .eslintrc.cjs
├── .prettierrc.cjs
└── dockerfile
```

---

## Vite 配置

```typescript
// vite.config.ts
import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')

  return {
    base: '/',
    plugins: [vue()],
    resolve: {
      alias: {
        '@': resolve(__dirname, 'src')
      }
    },
    server: {
      port: 3000,
      proxy: {
        '/api': {
          target: env.VITE_APP_API_URL,
          changeOrigin: true,
          rewrite: path => path.replace(/^\/api/, '')
        }
      }
    }
  }
})
```

## 环境变量配置

```bash
# .env.development
VITE_APP_TITLE=开发平台
VITE_APP_BASE_API=/api
VITE_APP_API_URL=http://localhost:8080
VITE_APP_UPLOAD_URL=http://localhost:8080/upload
```

---

## API 模块示例

```typescript
// src/api/modules/user.ts
import request from '@/utils/request'
import type { User, PageResult, UserQuery } from '@/types'

export const userApi = {
  // 分页查询
  getPage: (params: UserQuery) => request.get<PageResult<User>>('/system/user/page', { params }),

  // 获取详情
  getById: (id: number) => request.get<User>(`/system/user/${id}`),

  // 创建
  create: (data: Partial<User>) => request.post<number>('/system/user', data),

  // 更新
  update: (id: number, data: Partial<User>) => request.put<void>(`/system/user/${id}`, data),

  // 删除
  delete: (id: number) => request.delete<void>(`/system/user/${id}`)
}
```

## 响应拦截器

```typescript
// src/api/interceptors/response.ts
instance.interceptors.response.use(
  response => {
    const { data } = response
    if (data.code !== 200) {
      // 统一错误处理
      handleError(data)
      return Promise.reject(data)
    }
    return data.data
  },
  error => {
    // HTTP 错误处理
    handleHttpError(error)
    return Promise.reject(error)
  }
)
```

## Axios 请求实例

```typescript
// src/utils/request.ts
import axios from 'axios'
import { useUserStore } from '@/stores/modules/user'

const instance = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

// 请求拦截器 - 附加 Token
instance.interceptors.request.use(config => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.Authorization = `Bearer ${userStore.token}`
  }
  return config
})

export default instance
```

## Pinia Store 示例

```typescript
// src/stores/modules/user.ts
import { defineStore } from 'pinia'
import { userApi } from '@/api/modules/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: '',
    userInfo: null as UserInfo | null,
    permissions: [] as string[]
  }),
  actions: {
    async login(credentials: LoginParams) {
      const { token } = await userApi.login(credentials)
      this.token = token
    },
    async getUserInfo() {
      this.userInfo = await userApi.getCurrentUser()
    },
    logout() {
      this.token = ''
      this.userInfo = null
      this.permissions = []
    }
  },
  persist: {
    paths: ['token']
  }
})
```

## 路由守卫示例

```typescript
// src/router/guards/permission.ts
import { useUserStore } from '@/stores/modules/user'

const whiteList = ['/login', '/register']

router.beforeEach(async (to, from, next) => {
  const userStore = useUserStore()

  if (userStore.token) {
    if (to.path === '/login') {
      next({ path: '/' })
    } else {
      if (!userStore.userInfo) {
        await userStore.getUserInfo()
      }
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
```
