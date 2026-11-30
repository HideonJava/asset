import { get, post } from '@/utils/request'
import type { LoginForm, LoginResult, UserInfo } from '@/types/auth'

export function loginApi(data: LoginForm): Promise<LoginResult> {
  return post<LoginResult>('/auth/login', data)
}

export function getUserInfoApi(): Promise<UserInfo> {
  return get<UserInfo>('/auth/info')
}

export function logoutApi(): Promise<void> {
  return post<void>('/auth/logout')
}
