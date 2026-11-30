import { get } from '@/utils/request'
import type { PageResult } from '@/types/common'
import type {
  DashboardSummary,
  LedgerAsset,
  LedgerQuery,
  UsageAnalysis,
  ValueStats,
} from '@/types/ledger'

export function fetchLedgerAssets(params: LedgerQuery): Promise<PageResult<LedgerAsset>> {
  return get<PageResult<LedgerAsset>>('/ledger/assets', params)
}

export function fetchValueStats(params?: Record<string, unknown>): Promise<ValueStats> {
  return get<ValueStats>('/ledger/value-stats', params)
}

export function fetchUsageAnalysis(params?: Record<string, unknown>): Promise<UsageAnalysis> {
  return get<UsageAnalysis>('/ledger/usage-analysis', params)
}

export function fetchDashboardSummary(): Promise<DashboardSummary> {
  return get<DashboardSummary>('/dashboard/summary')
}
