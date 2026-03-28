<template>
  <div class="login-container">
    <!-- 顶部标题 -->
    <div class="login-title">
      <p>核心数据系统</p>
      <p class="company-name">gx0001</p>
    </div>

    <!-- 主体区域 -->
    <div class="login-main">
      <!-- 左侧白色表单区 -->
      <div class="main-left">
        <!-- 语言选择器 -->
        <div class="language">
          <span class="language-text"
            >简体中文 <el-icon class="arrow-down"><ArrowDown /></el-icon
          ></span>
        </div>
        <!-- 欢迎文字标题（两侧有线条装饰） -->
        <div class="form-title form-title-zh">欢迎登录核心数据系统</div>

        <!-- 登录表单 -->
        <el-form ref="formRef" :model="formData" :rules="rules" class="login-form" @keyup.enter="handleLogin">
          <el-form-item prop="username">
            <el-input v-model="formData.username" placeholder="请输入用户账号" maxlength="20" class="icon-sty" :prefix-icon="User" />
          </el-form-item>
          <el-form-item prop="password">
            <el-input v-model="formData.password" type="password" placeholder="请输入登录密码" show-password class="icon-sty" :prefix-icon="Lock" />
          </el-form-item>

          <i class="forget-emailLogin">短信验证码登录</i>
          <i class="forget-pwd" @click="openForgotPasswordDialog">忘记密码?</i>

          <div class="login-in">
            <el-button type="primary" round class="btn" :loading="loading" @click="handleLogin">登录</el-button>
          </div>
        </el-form>
      </div>

      <!-- 右侧图片区（纯背景图，没有蓝色圆形） -->
      <div class="main-right"></div>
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
import { User, Lock, ArrowDown } from '@element-plus/icons-vue'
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
$theme-color: #61c2aa;
$input-bg: #f2f5f5;

.login-container {
  width: 100%;
  min-height: 100vh;
  background: url('@/assets/images/login-bg.png') no-repeat center center;
  background-size: cover;
  font-family: 'Microsoft YaHei UI', 'Microsoft YaHei', sans-serif;
  overflow: hidden;
  position: relative;
}

.login-title {
  display: block;
  margin: 60px 0 70px;
  color: #333;
  font-size: 32px;
  font-weight: 600;
  text-align: center;
  letter-spacing: 2px;

  p {
    font-size: 32px;
    font-weight: 600;
    color: #333;
    letter-spacing: 2px;
    margin: 0;
  }

  .company-name {
    margin-top: 20px;
    font-size: 20px;
    font-weight: 500;
    color: #333;
    letter-spacing: 2px;
  }
}

.login-main {
  width: 960px;
  height: 510px;
  margin: 0 auto;
  position: relative;
  background-color: #fff;
  border-radius: 24px;
  box-shadow: rgba(81, 126, 255, 0.12) 0px 6px 20px 0px;
  overflow: visible;
}

.main-left {
  width: 450px;
  height: 100%;
  float: left;
  background-color: #fff;
  position: relative;
  display: block;
  padding: 0;
}

.form-title {
  width: 75%;
  margin: 0 auto;
  padding: 0 40px;
  text-align: center;
  position: relative;
  top: 23%;
  color: $theme-color;
  font-weight: 600;
  font-size: 18px;
}

/* 标题两侧的线条装饰 - 用伪元素实现 */
.form-title-zh {
  &::before,
  &::after {
    content: '';
    position: absolute;
    top: 50%;
    width: 38px;
    height: 2px;
    background-color: transparent;
  }

  &::before {
    background-image: linear-gradient(to left, $theme-color, #fff);
    left: 0;
  }

  &::after {
    background-image: linear-gradient(to right, $theme-color, #fff);
    right: 0;
  }
}

.login-form {
  width: 270px;
  margin: 0 90px;
  position: relative;
  top: 29%;

  .el-form-item {
    margin-bottom: 22px;
  }
}

/* 输入框样式 */
.icon-sty {
  :deep(.el-input__wrapper) {
    background-color: $input-bg;
    border-radius: 12px;
    box-shadow: none !important;
    padding: 0 15px 0 10px;

    &.is-focus {
      box-shadow: none !important;
    }
  }

  :deep(.el-input__inner) {
    background-color: $input-bg;
    border-radius: 12px;
    padding: 0 15px 0 35px;
    height: 40px;
    line-height: 40px;
    font-size: 14px;
    color: #606266;
    box-shadow: none !important;

    &::placeholder {
      color: #999;
    }

    &:focus {
      box-shadow: none !important;
      border: none;
    }
  }

  :deep(.el-input__prefix) {
    margin-right: 8px;

    .el-input__prefix-inner {
      .el-icon {
        border-right: 1px solid #999;
        height: 18px;
        line-height: 18px;
        width: 25px;
        color: #c0c4cc;
      }
    }
  }
}

/* 链接文字 - 用 i 标签实现，左右分布 */
.forget-emailLogin,
.forget-pwd {
  font-style: normal;
  font-size: 14px;
  color: $theme-color;
  cursor: pointer;
  margin-top: -4px;
}

.forget-emailLogin {
  float: left;
}

.forget-pwd {
  float: right;
}

/* 登录按钮区域 */
.login-in {
  clear: both;
  padding-top: 40px;

  .btn {
    width: 270px;
    height: 40px;
    background-color: $theme-color;
    border-color: $theme-color;
    border-radius: 20px;
    font-size: 14px;
    font-weight: 500;

    &:hover,
    &:focus {
      background-color: lighten($theme-color, 5%);
      border-color: lighten($theme-color, 5%);
    }
  }
}

/* 语言选择 - 在左侧顶部 */
.language {
  position: absolute;
  top: 10px;
  left: 30px;

  .language-text {
    color: $theme-color;
    font-size: 14px;
    cursor: default;

    .arrow-down {
      font-style: normal;
    }
  }
}

/* 右侧图片区 - 没有蓝色圆形，纯背景图 */
.main-right {
  width: 510px;
  height: 100%;
  float: right;
  background: url('@/assets/images/login-right.png') no-repeat center center;
  background-size: contain;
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
