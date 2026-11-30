import type { CodeType, PageQuery } from './common'

export interface CodeBindForm {
  assetId: number
  codeType: CodeType
  codeValue: string
}

export interface CodeBatch {
  id: number
  batchNo: string
  prefix: string
  startNo: number
  quantity: number
  codeType: CodeType
  status: string
  printTemplate?: string
  createTime?: string
}

export interface CodeBatchForm {
  prefix: string
  startNo: number
  quantity: number
  codeType: CodeType
  printTemplate?: string
}

export interface CodeBatchQuery extends PageQuery {
  batchNo?: string
  codeType?: CodeType
  status?: string
}

export interface PrintItem {
  code: string
  codeType: CodeType
  assetCode?: string
  assetName?: string
  label?: string
}

export interface QuickRegisterForm {
  codeType: CodeType
  codeValue: string
  assetName: string
  categoryId: number | undefined
  purchasePrice?: number
  locationId?: number
  remark?: string
}
