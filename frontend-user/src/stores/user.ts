import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getUserInfo as getUserInfoApi } from '@/api'
import { ElMessage } from 'element-plus'

export interface UserInfo {
  userId: number
  username: string
  nickname: string
  role: string
  avatar: string
  email?: string
  interests?: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  async function login(username: string, password: string) {
    const res = await loginApi({ username, password })
    const data = res.data?.data ?? res.data
    if (!data?.token) {
      ElMessage.error(res.data?.message || '登录失败')
      return
    }
    token.value = data.token
    localStorage.setItem('token', data.token)
    userInfo.value = {
      userId: data.userId,
      username: data.username,
      nickname: data.nickname,
      role: data.role,
      avatar: data.avatar,
    }
    ElMessage.success('登录成功')
    return data
  }

  async function register(form: { username: string; password: string; nickname: string; email: string }) {
    await registerApi(form)
    ElMessage.success('注册成功，请登录')
  }

  async function fetchUserInfo() {
    try {
      const res = await getUserInfoApi()
      const data = res.data?.data ?? res.data
      if (!data) return
      userInfo.value = {
        userId: data.userId ?? data.id,
        username: data.username,
        nickname: data.nickname,
        role: data.role,
        avatar: data.avatar,
        email: data.email,
        interests: data.interests,
      }
    } catch {
      logout()
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    ElMessage.success('已退出登录')
  }

  // 初始化：如果有 token 则拉取用户信息
  function init() {
    if (token.value) {
      fetchUserInfo()
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    login,
    register,
    fetchUserInfo,
    logout,
    init,
  }
})
