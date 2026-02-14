<template>
  <div class="auth-page">
    <div class="auth-bg">
      <div class="bg-orb bg-orb-1"></div>
      <div class="bg-orb bg-orb-2"></div>
      <div class="bg-orb bg-orb-3"></div>
    </div>

    <div class="auth-card glass-card">
      <div class="auth-header">
        <div class="auth-logo">
          <BookOpen :size="28" />
        </div>
        <h1 class="auth-title">欢迎回来</h1>
        <p class="auth-subtitle">登录以继续使用学习资源平台</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="auth-form" @submit.prevent="handleLogin">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="User"
            size="large"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="Lock"
            size="large"
            show-password
            @keyup.enter="handleLogin"
          />
        </el-form-item>

        <el-button
          type="primary"
          size="large"
          :loading="loading"
          class="auth-submit"
          @click="handleLogin"
        >
          登录
        </el-button>
      </el-form>

      <div class="auth-footer">
        <span class="auth-footer-text">还没有账号？</span>
        <router-link to="/register" class="auth-footer-link">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { BookOpen, User, Lock } from 'lucide-vue-next'
import { useUserStore } from '@/stores/user'
import type { FormInstance, FormRules } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form.username, form.password)
    const redirect = (route.query.redirect as string) || '/'
    router.push(redirect)
  } catch {
    // error handled in interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-6);
  position: relative;
  overflow: hidden;
}

.auth-bg {
  position: fixed;
  inset: 0;
  pointer-events: none;

  .bg-orb {
    position: absolute;
    border-radius: 50%;
    filter: blur(80px);
    opacity: 0.4;
  }

  .bg-orb-1 {
    width: 400px;
    height: 400px;
    background: var(--color-primary);
    top: -100px;
    right: -100px;
    opacity: 0.15;
  }

  .bg-orb-2 {
    width: 300px;
    height: 300px;
    background: var(--color-secondary);
    bottom: -50px;
    left: -50px;
    opacity: 0.12;
  }

  .bg-orb-3 {
    width: 200px;
    height: 200px;
    background: var(--color-accent);
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    opacity: 0.08;
  }
}

.auth-card {
  width: 100%;
  max-width: 420px;
  padding: var(--space-10);
  position: relative;
  z-index: 1;
}

.auth-header {
  text-align: center;
  margin-bottom: var(--space-8);

  .auth-logo {
    width: 56px;
    height: 56px;
    margin: 0 auto var(--space-5);
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, var(--color-primary), var(--color-secondary));
    border-radius: var(--radius-lg);
    color: #fff;
  }

  .auth-title {
    font-family: var(--font-heading);
    font-size: var(--text-2xl);
    font-weight: var(--font-bold);
    color: var(--text-primary);
    margin-bottom: var(--space-2);
  }

  .auth-subtitle {
    font-size: var(--text-sm);
    color: var(--text-tertiary);
  }
}

.auth-form {
  .el-form-item {
    margin-bottom: var(--space-5);
  }

  :deep(.el-input__wrapper) {
    padding: 6px 14px;
  }
}

.auth-submit {
  width: 100%;
  height: 44px;
  font-size: var(--text-base);
  margin-top: var(--space-2);
}

.auth-footer {
  text-align: center;
  margin-top: var(--space-6);

  .auth-footer-text {
    font-size: var(--text-sm);
    color: var(--text-tertiary);
  }

  .auth-footer-link {
    font-size: var(--text-sm);
    color: var(--color-primary-light);
    font-weight: var(--font-medium);
    text-decoration: none;
    margin-left: var(--space-1);

    &:hover {
      text-decoration: underline;
    }
  }
}
</style>
