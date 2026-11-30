import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types/common'
import type {
  DeptForm,
  DictDataForm,
  DictTypeForm,
  DictTypeQuery,
  MenuForm,
  RoleDetail,
  RoleForm,
  RoleQuery,
  SysDept,
  SysDictData,
  SysDictType,
  SysMenu,
  SysRole,
  SysUser,
  UserForm,
  UserQuery,
} from '@/types/system'

export function fetchUsers(params: UserQuery): Promise<PageResult<SysUser>> {
  return get<PageResult<SysUser>>('/system/users', params)
}

export function createUser(data: UserForm): Promise<SysUser> {
  return post<SysUser>('/system/users', data)
}

export function updateUser(id: number, data: UserForm): Promise<SysUser> {
  return put<SysUser>(`/system/users/${id}`, data)
}

export function deleteUser(id: number): Promise<void> {
  return del<void>(`/system/users/${id}`)
}

export function batchDeleteUsers(ids: number[]): Promise<void> {
  return del<void>('/system/users/batch', { ids })
}

export function fetchRoles(params: RoleQuery): Promise<PageResult<SysRole>> {
  return get<PageResult<SysRole>>('/system/roles', params)
}

export function fetchRolesAll(): Promise<SysRole[]> {
  return get<SysRole[]>('/system/roles/all')
}

export function fetchRoleDetail(id: number): Promise<RoleDetail> {
  return get<RoleDetail>(`/system/roles/${id}`)
}

export function createRole(data: RoleForm): Promise<void> {
  return post<void>('/system/roles', data)
}

export function updateRole(id: number, data: RoleForm): Promise<void> {
  return put<void>(`/system/roles/${id}`, data)
}

export function deleteRole(id: number): Promise<void> {
  return del<void>(`/system/roles/${id}`)
}

export function fetchMenus(): Promise<SysMenu[]> {
  return get<SysMenu[]>('/system/menus')
}

export function createMenu(data: MenuForm): Promise<void> {
  return post<void>('/system/menus', data)
}

export function updateMenu(id: number, data: MenuForm): Promise<void> {
  return put<void>(`/system/menus/${id}`, data)
}

export function deleteMenu(id: number): Promise<void> {
  return del<void>(`/system/menus/${id}`)
}

export function fetchDepts(): Promise<SysDept[]> {
  return get<SysDept[]>('/system/depts')
}

export function createDept(data: DeptForm): Promise<void> {
  return post<void>('/system/depts', data)
}

export function updateDept(id: number, data: DeptForm): Promise<void> {
  return put<void>(`/system/depts/${id}`, data)
}

export function deleteDept(id: number): Promise<void> {
  return del<void>(`/system/depts/${id}`)
}

export function fetchDictTypes(params: DictTypeQuery): Promise<PageResult<SysDictType>> {
  return get<PageResult<SysDictType>>('/system/dicts/types', params)
}

export function createDictType(data: DictTypeForm): Promise<void> {
  return post<void>('/system/dicts/types', data)
}

export function updateDictType(id: number, data: DictTypeForm): Promise<void> {
  return put<void>(`/system/dicts/types/${id}`, data)
}

export function deleteDictType(id: number): Promise<void> {
  return del<void>(`/system/dicts/types/${id}`)
}

export function fetchDictData(dictType: string): Promise<SysDictData[]> {
  return get<SysDictData[]>('/system/dicts/data', { dictType })
}

export function createDictData(data: DictDataForm): Promise<void> {
  return post<void>('/system/dicts/data', data)
}

export function updateDictData(id: number, data: DictDataForm): Promise<void> {
  return put<void>(`/system/dicts/data/${id}`, data)
}

export function deleteDictData(id: number): Promise<void> {
  return del<void>(`/system/dicts/data/${id}`)
}
