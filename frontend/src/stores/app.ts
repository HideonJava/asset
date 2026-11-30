import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const collapsed = ref(false)
  const title = ref(import.meta.env.VITE_APP_TITLE || '固定资产管理系统')

  function toggleSidebar(): void {
    collapsed.value = !collapsed.value
  }

  return {
    collapsed,
    title,
    toggleSidebar,
  }
})
