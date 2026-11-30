/** 统一 API 响应 */
export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

/** 分页结果 */
export interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

/** 分页查询参数 */
export interface PageQuery {
  current?: number
  size?: number
}

/** 树节点通用结构 */
export interface TreeNode {
  id: number
  parentId?: number | null
  label?: string
  children?: TreeNode[]
}

/** 资产状态枚举 */
export type AssetStatus =
  | 'in_use'
  | 'idle'
  | 'repairing'
  | 'scrapped'
  | 'transferring'

/** 单据状态 */
export type DocumentStatus =
  | 'draft'
  | 'pending'
  | 'approved'
  | 'rejected'
  | 'executing'
  | 'processing'
  | 'done'
  | 'closed'

/** 位置类型 */
export type LocationType = 'building' | 'floor' | 'room' | 'area'

/** 编码类型 */
export type CodeType = 'barcode' | 'qrcode' | 'rfid'

/** 折旧方法 */
export type DepreciationMethod = 'straight_line'

/** 盘点结果 */
export type InventoryResult = 'normal' | 'profit' | 'loss' | 'missing'

export const ASSET_STATUS_MAP: Record<AssetStatus, string> = {
  in_use: '在用',
  idle: '闲置',
  repairing: '维修中',
  scrapped: '报废',
  transferring: '调拨中',
}

export const DOCUMENT_STATUS_MAP: Record<DocumentStatus, string> = {
  draft: '草稿',
  pending: '待审',
  approved: '已审',
  rejected: '驳回',
  executing: '执行中',
  processing: '处理中',
  done: '已完成',
  closed: '已关闭',
}

export const LOCATION_TYPE_MAP: Record<LocationType, string> = {
  building: '楼栋',
  floor: '楼层',
  room: '房间',
  area: '区域',
}

export const CODE_TYPE_MAP: Record<CodeType, string> = {
  barcode: '条码',
  qrcode: '二维码',
  rfid: 'RFID',
}
