// 统一响应格式
interface ApiResult<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

// 登录请求参数
interface LoginParams {
  username: string
  password: string
}

// 登录响应数据
interface LoginResult {
  token: string
}

// 重置密码请求参数
interface ResetPasswordParams {
  contact: string      // 手机号或邮箱
  code: string         // 验证码
  newPassword: string  // 新密码
}
