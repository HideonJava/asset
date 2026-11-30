import type { DocumentStatus, InventoryResult, PageQuery } from './common'

export interface InventoryTask {
  id: number
  inventoryNo: string
  title: string
  scopeType: 'location' | 'category'
  scopeId?: number
  scopeName?: string
  status: DocumentStatus | 'draft' | 'processing' | 'done'
  startTime?: string
  endTime?: string
  remark?: string
  createTime?: string
  createBy?: string
}

export interface InventoryItem {
  id: number
  inventoryId: number
  assetId: number
  assetCode?: string
  assetName?: string
  bookLocationId?: number
  bookLocationName?: string
  actualLocationId?: number
  actualLocationName?: string
  result: InventoryResult
  scanTime?: string
  remark?: string
}

export interface InventoryDiff {
  total: number
  normal: number
  profit: number
  loss: number
  missing: number
  items: InventoryItem[]
}

export interface InventoryQuery extends PageQuery {
  inventoryNo?: string
  status?: string
  title?: string
}

export interface InventoryForm {
  id?: number
  title: string
  scopeType: 'location' | 'category'
  scopeId: number | undefined
  remark?: string
}

export interface InventoryScanForm {
  codeValue: string
  actualLocationId?: number
}
