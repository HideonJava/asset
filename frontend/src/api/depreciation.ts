import { get, post } from '@/utils/request'
import type { PageResult } from '@/types/common'
import type {
  DepreciationQuery,
  DepreciationRecord,
  DepreciationRunForm,
} from '@/types/depreciation'

export function runDepreciation(data: DepreciationRunForm): Promise<{ count: number }> {
  return post<{ count: number }>('/depreciations/run', data)
}

export function fetchDepreciations(
  params: DepreciationQuery,
): Promise<PageResult<DepreciationRecord>> {
  return get<PageResult<DepreciationRecord>>('/depreciations', params)
}

export function fetchAssetDepreciations(assetId: number): Promise<DepreciationRecord[]> {
  return get<DepreciationRecord[]>(`/depreciations/assets/${assetId}`)
}
