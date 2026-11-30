import type { DocumentStatus, PageQuery } from './common'

export interface TransferItem {
  id?: number
  assetId: number
  assetCode?: string
  assetName?: string
}

export interface Transfer {
  id: number
  transferNo: string
  fromLocationId?: number
  fromLocationName?: string
  toLocationId?: number
  toLocationName?: string
  fromUserId?: number
  fromUserName?: string
  toUserId?: number
  toUserName?: string
  fromDeptId?: number
  toDeptId?: number
  reason?: string
  status: DocumentStatus
  approveBy?: string
  approveTime?: string
  executeTime?: string
  items?: TransferItem[]
  createTime?: string
  createBy?: string
}

export interface TransferQuery extends PageQuery {
  transferNo?: string
  status?: DocumentStatus
}

export interface TransferForm {
  id?: number
  fromLocationId?: number
  toLocationId: number | undefined
  fromUserId?: number
  toUserId?: number
  fromDeptId?: number
  toDeptId?: number
  reason?: string
  assetIds: number[]
}
