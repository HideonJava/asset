import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types/common'
import type {
  RepairForm,
  RepairOrder,
  RepairQuery,
  ScrapForm,
  ScrapOrder,
  ScrapQuery,
} from '@/types/workflow'

export function fetchRepairs(params: RepairQuery): Promise<PageResult<RepairOrder>> {
  return get<PageResult<RepairOrder>>('/repairs', params)
}

export function getRepair(id: number): Promise<RepairOrder> {
  return get<RepairOrder>(`/repairs/${id}`)
}

export function createRepair(data: RepairForm): Promise<RepairOrder> {
  return post<RepairOrder>('/repairs', data)
}

export function updateRepair(id: number, data: RepairForm): Promise<RepairOrder> {
  return put<RepairOrder>(`/repairs/${id}`, data)
}

export function deleteRepair(id: number): Promise<void> {
  return del<void>(`/repairs/${id}`)
}

export function submitRepair(id: number): Promise<void> {
  return post<void>(`/repairs/${id}/submit`)
}

export function approveRepair(id: number, remark?: string): Promise<void> {
  return post<void>(`/repairs/${id}/approve`, { remark })
}

export function rejectRepair(id: number, remark?: string): Promise<void> {
  return post<void>(`/repairs/${id}/reject`, { remark })
}

export function executeRepair(id: number, data?: { cost?: number; resultDesc?: string }): Promise<void> {
  return post<void>(`/repairs/${id}/execute`, data)
}

export function closeRepair(id: number): Promise<void> {
  return post<void>(`/repairs/${id}/close`)
}

export function fetchScraps(params: ScrapQuery): Promise<PageResult<ScrapOrder>> {
  return get<PageResult<ScrapOrder>>('/scraps', params)
}

export function getScrap(id: number): Promise<ScrapOrder> {
  return get<ScrapOrder>(`/scraps/${id}`)
}

export function createScrap(data: ScrapForm): Promise<ScrapOrder> {
  return post<ScrapOrder>('/scraps', data)
}

export function updateScrap(id: number, data: ScrapForm): Promise<ScrapOrder> {
  return put<ScrapOrder>(`/scraps/${id}`, data)
}

export function deleteScrap(id: number): Promise<void> {
  return del<void>(`/scraps/${id}`)
}

export function submitScrap(id: number): Promise<void> {
  return post<void>(`/scraps/${id}/submit`)
}

export function approveScrap(id: number, remark?: string): Promise<void> {
  return post<void>(`/scraps/${id}/approve`, { remark })
}

export function rejectScrap(id: number, remark?: string): Promise<void> {
  return post<void>(`/scraps/${id}/reject`, { remark })
}

export function executeScrap(id: number): Promise<void> {
  return post<void>(`/scraps/${id}/execute`)
}

export function closeScrap(id: number): Promise<void> {
  return post<void>(`/scraps/${id}/close`)
}
