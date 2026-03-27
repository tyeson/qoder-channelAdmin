<template>
  <div class="login-container">
    <div class="login-card">
      <h1 class="login-title">后台管理系统</h1>
      <el-form ref="formRef" :model="formData" :rules="rules" class="login-form" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="formData.username" placeholder="请输入账号" size="large" clearable>
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" size="large" show-password>
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item class="login-btn-item">
          <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleLogin"> 登 录 </el-button>
          <div class="forgot-password-link" @click="openForgotPasswordDialog">忘记密码？</div>
        </el-form-item>
      </el-form>
    </div>

    <!-- 忘记密码弹窗 -->
    <el-dialog v-model="forgotPasswordVisible" title="重置密码" width="460px" :close-on-click-modal="false" destroy-on-close>
      <el-form ref="forgotPasswordFormRef" :model="forgotPasswordForm" :rules="forgotPasswordRules" label-width="120px" class="forgot-password-form">
        <el-form-item label="手机号/邮箱" prop="contact">
          <el-input v-model="forgotPasswordForm.contact" placeholder="请输入手机号或邮箱" clearable />
        </el-form-item>
        <el-form-item label="验证码" prop="code">
          <div class="code-input-wrapper">
            <el-input v-model="forgotPasswordForm.code" placeholder="请输入验证码" maxlength="6" />
            <el-button type="primary" :disabled="countdown > 0 || !forgotPasswordForm.contact" @click="handleSendCode">
              {{ countdown > 0 ? `${countdown}s后重试` : '获取验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="forgotPasswordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="forgotPasswordVisible = false">取消</el-button>
          <el-button type="primary" :loading="resetLoading" @click="handleResetPassword">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/modules/user'
import { authApi } from '@/api/modules/auth'
import { usernamePattern, passwordMinLength, passwordMaxLength, phonePattern, emailPattern, codePattern } from '@/utils/validate'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const formData = reactive({
  username: '',
  password: ''
})

const rules = reactive<FormRules>({
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { pattern: usernamePattern, message: '账号只能包含数字和英文字母', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: passwordMinLength, max: passwordMaxLength, message: '密码长度必须大于6位小于16位', trigger: 'blur' }
  ]
})

const handleLogin = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async valid => {
    if (!valid) return

    loading.value = true
    try {
      await userStore.login(formData)
      const redirect = (route.query.redirect as string) || '/'
      router.push(redirect)
      ElMessage.success('登录成功')
    } catch (error: any) {
      // 错误已在 request.ts 中处理
    } finally {
      loading.value = false
    }
  })
}

// ==================== 忘记密码相关 ====================
const forgotPasswordVisible = ref(false)
const forgotPasswordFormRef = ref<FormInstance>()
const resetLoading = ref(false)
const countdown = ref(0)
let countdownTimer: ReturnType<typeof setInterval> | null = null

const forgotPasswordForm = reactive({
  contact: '',
  code: '',
  newPassword: ''
})

// 自定义校验：手机号或邮箱
const validateContact = (rule: any, value: string, callback: Function) => {
  if (!value) {
    callback(new Error('请输入手机号或邮箱'))
    return
  }
  // 判断是否为纯数字（手机号）
  if (/^\d+$/.test(value)) {
    if (!phonePattern.test(value)) {
      callback(new Error('请输入正确的手机号'))
      return
    }
  } else {
    if (!emailPattern.test(value)) {
      callback(new Error('请输入正确的电子邮箱'))
      return
    }
  }
  callback()
}

const forgotPasswordRules = reactive<FormRules>({
  contact: [{ required: true, validator: validateContact, trigger: 'blur' }],
  code: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { pattern: codePattern, message: '验证码为6位数字', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: passwordMinLength, max: passwordMaxLength, message: '密码长度必须大于6位小于16位', trigger: 'blur' }
  ]
})

// 打开忘记密码弹窗
const openForgotPasswordDialog = () => {
  forgotPasswordVisible.value = true
  // 重置表单
  forgotPasswordForm.contact = ''
  forgotPasswordForm.code = ''
  forgotPasswordForm.newPassword = ''
}

// 发送验证码
const handleSendCode = async () => {
  if (!forgotPasswordForm.contact) {
    ElMessage.warning('请先输入手机号或邮箱')
    return
  }

  // 校验联系方式格式
  const isPhone = /^\d+$/.test(forgotPasswordForm.contact)
  if (isPhone) {
    if (!phonePattern.test(forgotPasswordForm.contact)) {
      ElMessage.error('请输入正确的手机号')
      return
    }
  } else {
    if (!emailPattern.test(forgotPasswordForm.contact)) {
      ElMessage.error('请输入正确的电子邮箱')
      return
    }
  }

  try {
    await authApi.sendCode(forgotPasswordForm.contact)
    ElMessage.success('验证码已发送')
    // 开始倒计时
    countdown.value = 60
    countdownTimer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0 && countdownTimer) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
    }, 1000)
  } catch (error: any) {
    // 错误已在 request.ts 中处理
  }
}

// 重置密码
const handleResetPassword = async () => {
  if (!forgotPasswordFormRef.value) return

  await forgotPasswordFormRef.value.validate(async valid => {
    if (!valid) return

    resetLoading.value = true
    try {
      await authApi.resetPassword(forgotPasswordForm)
      ElMessage.success('密码重置成功')
      forgotPasswordVisible.value = false
      // 清理倒计时
      if (countdownTimer) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
      countdown.value = 0
    } catch (error: any) {
      // 错误已在 request.ts 中处理
    } finally {
      resetLoading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
.login-container {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
  padding: 40px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.login-title {
  text-align: center;
  font-size: 24px;
  color: #303133;
  margin-bottom: 30px;
  font-weight: 500;
}

.login-form {
  .el-form-item {
    margin-bottom: 24px;
  }
}

.login-btn-item {
  :deep(.el-form-item__content) {
    flex-direction: column;
    align-items: flex-end;
  }
}

.login-btn {
  width: 100%;
}

.forgot-password-link {
  margin-top: 12px;
  font-size: 14px;
  color: #667eea;
  cursor: pointer;
  transition: color 0.3s;

  &:hover {
    color: #764ba2;
  }
}

// 忘记密码弹窗样式
.forgot-password-form {
  padding: 20px 20px 0;

  .code-input-wrapper {
    display: flex;
    gap: 12px;

    .el-input {
      flex: 1;
    }

    .el-button {
      width: 120px;
      flex-shrink: 0;
    }
  }
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
