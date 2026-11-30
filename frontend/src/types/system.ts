import type { PageQuery } from './common'

export interface SysUser {
  id: number
  username: string
  realName: string
  phone?: string
  email?: string
  deptId?: number
  deptName?: string
  status: number
  roleIds?: number[]
  roleNames?: string[]
  createTime?: string
}

export interface UserQuery extends PageQuery {
  username?: string
  realName?: string
  status?: number
  deptId?: number
}

export interface UserForm {
  id?: number
  username: string
  password?: string
  realName: string
  phone?: string
  email?: string
  deptId?: number | undefined
  status: number
  roleIds: number[]
}

export interface SysRole {
  id: number
  roleCode: string
  roleName: string
  status: number
  remark?: string
}

export interface SysDept {
  id: number
  parentId: number | null
  deptName: string
  sort: number
  status: number
  children?: SysDept[]
}
