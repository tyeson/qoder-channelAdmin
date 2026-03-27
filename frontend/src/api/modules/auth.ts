import request from '@/utils/request'

export const authApi = {
  login: (data: LoginParams) => request.post<LoginResult>('/auth/login', data)
}
