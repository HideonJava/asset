import type { DepreciationMethod, PageQuery } from './common'

export interface DepreciationRecord {
  id: number
  assetId: number
  assetCode?: string
  assetName?: string
  period: string
  method: DepreciationMethod
  originalValue: number
  depreciationAmount: number
  accumulated: number
  netValue: number
  status: string
  createTime?: string
}

export interface DepreciationQuery extends PageQuery {
  period?: string
  assetCode?: string
  assetId?: number
}

export interface DepreciationRunForm {
  period: string
  assetIds?: number[]
}
