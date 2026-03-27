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
