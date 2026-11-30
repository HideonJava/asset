import { createRouter, createWebHistory } from 'vue-router'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'
import { constantRoutes } from './routes'
import { getToken } from '@/utils/request'
import { useUserStore } from '@/stores/user'
import { hasPermission } from '@/utils/auth'

NProgress.configure({ showSpinner: false })

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: constantRoutes,
  scrollBehavior: () => ({ top: 0 }),
})

const whiteList = ['/login']

router.beforeEach(async (to, _from, next) => {
  NProgress.start()
  const token = getToken()
  document.title = `${(to.meta.title as string) || ''} - 固定资产管理系统`

  if (token) {
    if (to.path === '/login') {
      next({ path: '/' })
      return
    }
    const userStore = useUserStore()
    if (!userStore.userInfo) {
      try {
        await userStore.fetchUserInfo()
      } catch {
        userStore.reset()
        next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
        return
      }
    }
    const permission = to.meta.permission as string | undefined
    // 后端未下发权限码时放行页面，由菜单侧过滤展示
    if (
      permission &&
      userStore.permissions.length > 0 &&
      !hasPermission(userStore.permissions, permission, userStore.isAdmin)
    ) {
      next('/dashboard')
      return
    }
    next()
  } else if (whiteList.includes(to.path) || to.meta.public) {
    next()
  } else {
    next(`/login?redirect=${encodeURIComponent(to.fullPath)}`)
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
