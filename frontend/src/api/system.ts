import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types/common'
import type { SysDept, SysRole, SysUser, UserForm, UserQuery } from '@/types/system'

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

export function fetchRoles(): Promise<SysRole[]> {
  return get<SysRole[]>('/system/roles')
}

export function fetchDepts(): Promise<SysDept[]> {
  return get<SysDept[]>('/system/depts')
}
