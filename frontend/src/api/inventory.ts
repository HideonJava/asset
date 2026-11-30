import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types/common'
import type {
  InventoryDiff,
  InventoryForm,
  InventoryQuery,
  InventoryScanForm,
  InventoryTask,
} from '@/types/inventory'

export function fetchInventories(params: InventoryQuery): Promise<PageResult<InventoryTask>> {
  return get<PageResult<InventoryTask>>('/inventories', params)
}

export function getInventory(id: number): Promise<InventoryTask> {
  return get<InventoryTask>(`/inventories/${id}`)
}

export function createInventory(data: InventoryForm): Promise<InventoryTask> {
  return post<InventoryTask>('/inventories', data)
}

export function updateInventory(id: number, data: InventoryForm): Promise<InventoryTask> {
  return put<InventoryTask>(`/inventories/${id}`, data)
}

export function deleteInventory(id: number): Promise<void> {
  return del<void>(`/inventories/${id}`)
}

export function startInventory(id: number): Promise<void> {
  return post<void>(`/inventories/${id}/start`)
}

export function scanInventory(id: number, data: InventoryScanForm): Promise<void> {
  return post<void>(`/inventories/${id}/scan`, data)
}

export function getInventoryDiff(id: number): Promise<InventoryDiff> {
  return get<InventoryDiff>(`/inventories/${id}/diff`)
}

export function completeInventory(id: number): Promise<void> {
  return post<void>(`/inventories/${id}/complete`)
}
