export interface LoginForm {
  username: string
  password: string
}

export interface LoginResult {
  token: string
  expiresIn?: number
}

export interface MenuItem {
  id: number
  parentId: number | null
  name: string
  menuName?: string
  path: string
  component?: string
  icon?: string
  permission?: string
  perms?: string
  sort?: number
  children?: MenuItem[]
}

export interface UserInfo {
  id: number
  username: string
  realName: string
  phone?: string
  email?: string
  deptId?: number
  deptName?: string
  roles: string[]
  permissions: string[]
  menus: MenuItem[]
}
