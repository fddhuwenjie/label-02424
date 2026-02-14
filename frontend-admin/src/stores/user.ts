import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login as loginApi, getAuthInfo } from '@/api'
import router from '@/router'

interface UserInfo {
  userId: number
  username: string
  nickname: string
  role: string
  avatar: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref<UserInfo | null>(null)

  async function login(username: string, password: string) {
    const res: any = await loginApi({ username, password })
    const data = res.data ?? res
    token.value = data.token
    localStorage.setItem('token', data.token)
    userInfo.value = {
      userId: data.userId,
      username: data.username,
      nickname: data.nickname,
      role: data.role,
      avatar: data.avatar,
    }
  }

  async function fetchInfo() {
    const res: any = await getAuthInfo()
    const data = res.data ?? res
    userInfo.value = data
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    router.push('/login')
  }

  return { token, userInfo, login, fetchInfo, logout }
})
