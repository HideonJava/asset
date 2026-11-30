import type { MenuItem } from '@/types/auth'

/** 根据权限码过滤菜单树 */
export function filterMenusByPermissions(
  menus: MenuItem[],
  permissions: string[],
  isAdmin: boolean,
): MenuItem[] {
  if (isAdmin) return menus
  const result: MenuItem[] = []
  for (const menu of menus) {
    const children = menu.children
      ? filterMenusByPermissions(menu.children, permissions, false)
      : undefined
    const perm = menu.permission || menu.perms
    const hasPermission =
      !perm ||
      permissions.includes(perm) ||
      permissions.includes('*') ||
      (children && children.length > 0)
    if (hasPermission) {
      result.push({ ...menu, children })
    }
  }
  return result
}

export function hasPermission(
  permissions: string[],
  code: string | string[],
  isAdmin = false,
): boolean {
  if (isAdmin || permissions.includes('*')) return true
  const codes = Array.isArray(code) ? code : [code]
  return codes.some((c) => permissions.includes(c))
}
