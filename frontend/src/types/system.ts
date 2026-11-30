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
  sort?: number
  status: number
  remark?: string
}

export interface RoleQuery extends PageQuery {
  roleName?: string
}

export interface RoleForm {
  id?: number
  roleCode: string
  roleName: string
  sort: number
  status: number
  remark?: string
  menuIds: number[]
}

export interface RoleDetail {
  role: SysRole
  menuIds: number[]
}

export interface SysDept {
  id: number
  parentId: number | null
  deptName: string
  deptCode?: string
  sort: number
  leader?: string
  phone?: string
  status: number
  children?: SysDept[]
}

export interface DeptForm {
  id?: number
  parentId: number | null
  deptName: string
  deptCode?: string
  sort: number
  leader?: string
  phone?: string
  status: number
}

export interface SysMenu {
  id: number
  parentId: number | null
  menuName: string
  name?: string
  menuType: string
  path?: string
  component?: string
  perms?: string
  permission?: string
  icon?: string
  sort: number
  visible: number
  status: number
  children?: SysMenu[]
}

export interface MenuForm {
  id?: number
  parentId: number | null
  menuName: string
  menuType: string
  path?: string
  component?: string
  perms?: string
  icon?: string
  sort: number
  visible: number
  status: number
}

export interface SysDictType {
  id: number
  dictType: string
  dictName: string
  status: number
  remark?: string
}

export interface DictTypeQuery extends PageQuery {
  dictName?: string
}

export interface DictTypeForm {
  id?: number
  dictType: string
  dictName: string
  status: number
  remark?: string
}

export interface SysDictData {
  id: number
  dictType: string
  dictLabel: string
  dictValue: string
  sort: number
  status: number
  remark?: string
}

export interface DictDataForm {
  id?: number
  dictType: string
  dictLabel: string
  dictValue: string
  sort: number
  status: number
  remark?: string
}
