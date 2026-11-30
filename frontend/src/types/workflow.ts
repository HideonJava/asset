import type { DocumentStatus, PageQuery } from './common'

export interface RepairOrder {
  id: number
  repairNo: string
  assetId: number
  assetCode?: string
  assetName?: string
  faultDesc: string
  status: DocumentStatus
  reporter?: string
  assignee?: string
  cost?: number
  resultDesc?: string
  createTime?: string
  approveBy?: string
  approveTime?: string
}

export interface RepairQuery extends PageQuery {
  repairNo?: string
  status?: DocumentStatus
  assetCode?: string
}

export interface RepairForm {
  id?: number
  assetId: number | undefined
  faultDesc: string
  assignee?: string
  remark?: string
}

export interface ScrapOrder {
  id: number
  scrapNo: string
  assetId: number
  assetCode?: string
  assetName?: string
  reason: string
  residualValue?: number
  status: DocumentStatus
  createTime?: string
  approveBy?: string
  approveTime?: string
  executeTime?: string
}

export interface ScrapQuery extends PageQuery {
  scrapNo?: string
  status?: DocumentStatus
  assetCode?: string
}

export interface ScrapForm {
  id?: number
  assetId: number | undefined
  reason: string
  residualValue?: number
}
