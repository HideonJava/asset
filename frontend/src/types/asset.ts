import type { AssetStatus, DepreciationMethod, PageQuery } from './common'

export interface AssetCategory {
  id: number
  parentId: number | null
  categoryCode: string
  categoryName: string
  depreciationMethod: DepreciationMethod
  usefulLifeMonths: number
  residualRate: number
  sort: number
  status: number
  children?: AssetCategory[]
}

export interface Asset {
  id: number
  assetCode: string
  assetName: string
  categoryId: number
  categoryName?: string
  brand?: string
  model?: string
  imageUrl?: string
  purchaseDate?: string
  purchasePrice: number
  supplier?: string
  snCode?: string
  barcode?: string
  rfidCode?: string
  locationId?: number
  locationName?: string
  userId?: number
  userName?: string
  deptId?: number
  deptName?: string
  status: AssetStatus
  depreciationMethod: DepreciationMethod
  usefulLifeMonths: number
  residualRate: number
  accumulatedDepreciation: number
  netValue: number
  startUseDate?: string
  remark?: string
  version?: number
  createTime?: string
  updateTime?: string
}

export interface AssetQuery extends PageQuery {
  assetCode?: string
  assetName?: string
  categoryId?: number
  status?: AssetStatus
  locationId?: number
  deptId?: number
  keyword?: string
}

export interface AssetForm {
  id?: number
  assetCode: string
  assetName: string
  categoryId: number | undefined
  brand?: string
  model?: string
  imageUrl?: string
  purchaseDate?: string
  purchasePrice: number | undefined
  supplier?: string
  snCode?: string
  barcode?: string
  rfidCode?: string
  locationId?: number | undefined
  userId?: number | undefined
  deptId?: number | undefined
  status: AssetStatus
  depreciationMethod: DepreciationMethod
  usefulLifeMonths: number
  residualRate: number
  startUseDate?: string
  remark?: string
}

export interface AssetStatusUpdate {
  status: AssetStatus
  remark?: string
}

export interface AssetStatusLog {
  id: number
  assetId: number
  fromStatus: AssetStatus
  toStatus: AssetStatus
  bizType?: string
  bizId?: number
  remark?: string
  createBy?: string
  createTime?: string
}
