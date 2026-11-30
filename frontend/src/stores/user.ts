import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { loginApi, getUserInfoApi, logoutApi } from '@/api/auth'
import { clearToken, getToken, setToken } from '@/utils/request'
import { filterMenusByPermissions } from '@/utils/auth'
import { staticMenus } from '@/router/menus'
import type { LoginForm, MenuItem, UserInfo } from '@/types/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const userInfo = ref<UserInfo | null>(null)

  const isLoggedIn = computed(() => !!token.value)
  const roles = computed(() => userInfo.value?.roles || [])
  const permissions = computed(() => userInfo.value?.permissions || [])
  const isAdmin = computed(
    () => roles.value.includes('admin') || roles.value.includes('ROLE_ADMIN'),
  )

  const menus = computed<MenuItem[]>(() => {
    const fromBackend = !!(userInfo.value?.menus && userInfo.value.menus.length > 0)
    const source = fromBackend ? userInfo.value!.menus : staticMenus
    // 后端未下发权限码时（开发联调），静态菜单全量展示；管理员始终全量
    if (isAdmin.value || (!fromBackend && permissions.value.length === 0)) {
      return source
    }
    return filterMenusByPermissions(source, permissions.value, false)
  })

  async function login(form: LoginForm): Promise<void> {
    const res = await loginApi(form)
    token.value = res.token
    setToken(res.token)
    await fetchUserInfo()
  }

  async function fetchUserInfo(): Promise<UserInfo> {
    const info = await getUserInfoApi()
    userInfo.value = info
    return info
  }

  async function logout(): Promise<void> {
    try {
      if (token.value) {
        await logoutApi()
      }
    } catch {
      // ignore logout errors
    } finally {
      reset()
    }
  }

  function reset(): void {
    token.value = ''
    userInfo.value = null
    clearToken()
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    roles,
    permissions,
    isAdmin,
    menus,
    login,
    fetchUserInfo,
    logout,
    reset,
  }
})
