import type { AssetStatus, PageQuery } from './common'
import type { Asset } from './asset'

export interface LedgerQuery extends PageQuery {
  assetCode?: string
  assetName?: string
  categoryId?: number
  status?: AssetStatus
  locationId?: number
  deptId?: number
  purchaseDateStart?: string
  purchaseDateEnd?: string
  minValue?: number
  maxValue?: number
}

export type LedgerAsset = Asset

export interface ValueStats {
  totalOriginalValue: number
  totalNetValue: number
  totalAccumulated: number
  byCategory: Array<{ name: string; originalValue: number; netValue: number; count: number }>
  byStatus: Array<{ status: AssetStatus; count: number; netValue: number }>
  trend: Array<{ period: string; originalValue: number; netValue: number }>
}

export interface UsageAnalysis {
  deptUsage: Array<{ deptName: string; count: number; netValue: number }>
  locationUsage: Array<{ locationName: string; count: number }>
  idleRate: number
  repairingRate: number
}

export interface DashboardSummary {
  totalAssets: number
  totalOriginalValue: number
  totalNetValue: number
  idleCount: number
  repairingCount: number
  pendingTransfers: number
  pendingRepairs: number
  pendingScraps: number
  pendingInventories: number
  statusDistribution: Array<{ status: AssetStatus; count: number }>
  valueTrend: Array<{ period: string; originalValue: number; netValue: number }>
  recentTodos: Array<{
    id: number
    type: string
    title: string
    status: string
    createTime: string
  }>
}
