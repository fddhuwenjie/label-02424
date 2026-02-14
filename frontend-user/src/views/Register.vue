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
          <UserPlus :size="28" />
        </div>
        <h1 class="auth-title">创建账号</h1>
        <p class="auth-subtitle">加入学习资源平台，发现优质内容</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" class="auth-form" @submit.prevent="handleRegister">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="用户名"
            :prefix-icon="UserIcon"
            size="large"
          />
        </el-form-item>

        <el-form-item prop="nickname">
          <el-input
            v-model="form.nickname"
            placeholder="昵称"
            :prefix-icon="Smile"
            size="large"
          />
        </el-form-item>

        <el-form-item prop="email">
          <el-input
            v-model="form.email"
            placeholder="邮箱"
            :prefix-icon="Mail"
            size="large"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :prefix-icon="LockIcon"
            size="large"
            show-password
          />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="确认密码"
            :prefix-icon="ShieldCheck"
            size="large"
            show-password
            @keyup.enter="handleRegister"
          />
        </el-form-item>

        <el-button
          type="primary"
          size="large"
          :loading="loading"
          class="auth-submit"
          @click="handleRegister"
        >
          注册
        </el-button>
      </el-form>

      <div class="auth-footer">
        <span class="auth-footer-text">已有账号？</span>
        <router-link to="/login" class="auth-footer-link">立即登录</router-link>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { UserPlus, User as UserIcon, Lock as LockIcon, Mail, Smile, ShieldCheck } from 'lucide-vue-next'
import { useUserStore } from '@/stores/user'
import type { FormInstance, FormRules } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  username: '',
  nickname: '',
  email: '',
  password: '',
  confirmPassword: '',
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为 3-20 个字符', trigger: 'blur' },
  ],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
}

async function handleRegister() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.register({
      username: form.username,
      password: form.password,
      nickname: form.nickname,
      email: form.email,
    })
    router.push('/login')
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
    background: var(--color-secondary);
    top: -100px;
    left: -100px;
    opacity: 0.15;
  }

  .bg-orb-2 {
    width: 300px;
    height: 300px;
    background: var(--color-primary);
    bottom: -50px;
    right: -50px;
    opacity: 0.12;
  }

  .bg-orb-3 {
    width: 200px;
    height: 200px;
    background: var(--color-accent);
    top: 40%;
    left: 60%;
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
    background: linear-gradient(135deg, var(--color-secondary), var(--color-primary));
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
