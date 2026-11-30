import dayjs from 'dayjs'
import {
  ASSET_STATUS_MAP,
  DOCUMENT_STATUS_MAP,
  LOCATION_TYPE_MAP,
  CODE_TYPE_MAP,
  type AssetStatus,
  type DocumentStatus,
  type LocationType,
  type CodeType,
} from '@/types/common'

export function formatDate(value?: string | null, pattern = 'YYYY-MM-DD'): string {
  if (!value) return '-'
  return dayjs(value).format(pattern)
}

export function formatDateTime(value?: string | null): string {
  return formatDate(value, 'YYYY-MM-DD HH:mm:ss')
}

export function formatMoney(value?: number | null): string {
  if (value === null || value === undefined || Number.isNaN(value)) return '-'
  return value.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

export function assetStatusLabel(status?: AssetStatus): string {
  return status ? ASSET_STATUS_MAP[status] || status : '-'
}

export function documentStatusLabel(status?: DocumentStatus | string): string {
  if (!status) return '-'
  return DOCUMENT_STATUS_MAP[status as DocumentStatus] || status
}

export function locationTypeLabel(type?: LocationType): string {
  return type ? LOCATION_TYPE_MAP[type] || type : '-'
}

export function codeTypeLabel(type?: CodeType): string {
  return type ? CODE_TYPE_MAP[type] || type : '-'
}

export function assetStatusTagType(
  status?: AssetStatus,
): 'success' | 'info' | 'warning' | 'danger' | 'primary' {
  switch (status) {
    case 'in_use':
      return 'success'
    case 'idle':
      return 'info'
    case 'repairing':
      return 'warning'
    case 'scrapped':
      return 'danger'
    case 'transferring':
      return 'primary'
    default:
      return 'info'
  }
}

export function documentStatusTagType(
  status?: string,
): 'success' | 'info' | 'warning' | 'danger' | 'primary' {
  switch (status) {
    case 'draft':
      return 'info'
    case 'pending':
      return 'warning'
    case 'approved':
      return 'primary'
    case 'rejected':
      return 'danger'
    case 'executing':
    case 'processing':
      return 'warning'
    case 'done':
    case 'closed':
      return 'success'
    default:
      return 'info'
  }
}
