import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types/common'
import type { Transfer, TransferForm, TransferQuery } from '@/types/transfer'

export function fetchTransfers(params: TransferQuery): Promise<PageResult<Transfer>> {
  return get<PageResult<Transfer>>('/transfers', params)
}

export function getTransfer(id: number): Promise<Transfer> {
  return get<Transfer>(`/transfers/${id}`)
}

export function createTransfer(data: TransferForm): Promise<Transfer> {
  return post<Transfer>('/transfers', data)
}

export function updateTransfer(id: number, data: TransferForm): Promise<Transfer> {
  return put<Transfer>(`/transfers/${id}`, data)
}

export function deleteTransfer(id: number): Promise<void> {
  return del<void>(`/transfers/${id}`)
}

export function submitTransfer(id: number): Promise<void> {
  return post<void>(`/transfers/${id}/submit`)
}

export function approveTransfer(id: number, remark?: string): Promise<void> {
  return post<void>(`/transfers/${id}/approve`, { remark })
}

export function rejectTransfer(id: number, remark?: string): Promise<void> {
  return post<void>(`/transfers/${id}/reject`, { remark })
}

export function executeTransfer(id: number): Promise<void> {
  return post<void>(`/transfers/${id}/execute`)
}
