// 账号校验：只允许数字、英文字母、或其组合
export const usernamePattern = /^[a-zA-Z0-9]+$/

// 密码校验：大于6位，小于16位
export const passwordMinLength = 7
export const passwordMaxLength = 15
