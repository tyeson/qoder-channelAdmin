import { defineStore } from 'pinia'
import { authApi } from '@/api/modules/auth'
import { getToken, setToken, removeToken } from '@/utils/cache'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: getToken()
  }),
  actions: {
    async login(params: LoginParams) {
      const data = await authApi.login(params)
      this.token = data.token
      setToken(data.token)
    },
    logout() {
      this.token = ''
      removeToken()
    }
  }
})
