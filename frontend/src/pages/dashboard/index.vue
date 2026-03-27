<template>
  <div class="dashboard-container">
    <div class="welcome-content">
      <h1 class="welcome-title">欢迎来到Java+Vue3的全栈项目</h1>
      <p class="welcome-subtitle">后台管理系统</p>
    </div>
  </div>
</template>

<script setup lang="ts"></script>

<style lang="scss" scoped>
.dashboard-container {
  width: 100%;
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  background-color: #f5f7fa;
}

.welcome-content {
  text-align: center;
}

.welcome-title {
  font-size: 32px;
  color: #303133;
  margin-bottom: 16px;
  font-weight: 500;
}

.welcome-subtitle {
  font-size: 16px;
  color: #909399;
}
</style>
