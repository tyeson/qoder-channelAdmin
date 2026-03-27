import request from '@/utils/request'

export const authApi = {
  login: (data: LoginParams) => request.post<LoginResult>('/auth/login', data),

  // 发送验证码
  sendCode: (contact: string) => request.post<void>('/auth/send-code', { contact }),

  // 重置密码
  resetPassword: (data: ResetPasswordParams) => request.post<void>('/auth/reset-password', data)
}
