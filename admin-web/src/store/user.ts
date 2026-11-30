import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { tokenStorage, userStorage } from '@/utils/storage'
import { authApi, type LoginUserInfo } from '@/api/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref<string>('')
  const userInfo = ref<LoginUserInfo | null>(null)

  const isLoggedIn = computed(() => !!token.value)

  function loadFromStorage() {
    const t = tokenStorage.get()
    if (t) token.value = t
    const u = userStorage.get<LoginUserInfo>()
    if (u) userInfo.value = u
  }

  function setAuth(t: string, info: LoginUserInfo) {
    token.value = t
    userInfo.value = info
    tokenStorage.set(t)
    userStorage.set(info)
  }

  async function logout() {
    if (token.value) {
      try { await authApi.logout() } catch { /* clear local session */ }
    }
    token.value = ''
    userInfo.value = null
    tokenStorage.clear()
    userStorage.clear()
  }

  return { token, userInfo, isLoggedIn, loadFromStorage, setAuth, logout }
})
