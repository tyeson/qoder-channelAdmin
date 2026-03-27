// 账号校验：只允许数字、英文字母、或其组合
export const usernamePattern = /^[a-zA-Z0-9]+$/

// 密码校验：大于6位，小于16位
export const passwordMinLength = 7
export const passwordMaxLength = 15

// 手机号校验：11位数字，以1开头
export const phonePattern = /^1\d{10}$/

// 邮箱校验：标准邮箱格式
export const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/

// 验证码校验：6位数字
export const codePattern = /^\d{6}$/
