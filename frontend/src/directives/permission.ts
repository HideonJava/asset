import type { App, Directive } from 'vue'
import { useUserStore } from '@/stores/user'
import { hasPermission } from '@/utils/auth'

const permissionDirective: Directive<HTMLElement, string | string[]> = {
  mounted(el, binding) {
    const userStore = useUserStore()
    const value = binding.value
    if (!value) return
    if (!hasPermission(userStore.permissions, value, userStore.isAdmin)) {
      el.parentNode?.removeChild(el)
    }
  },
}

export function setupPermissionDirective(app: App): void {
  app.directive('permission', permissionDirective)
}
