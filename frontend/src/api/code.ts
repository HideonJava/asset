import { get, post } from '@/utils/request'
import type { PageResult } from '@/types/common'
import type {
  CodeBatch,
  CodeBatchForm,
  CodeBatchQuery,
  CodeBindForm,
  PrintItem,
  QuickRegisterForm,
} from '@/types/code'
import type { Asset } from '@/types/asset'

export function bindAssetCode(data: CodeBindForm): Promise<void> {
  return post<void>('/asset-codes/bind', data)
}

export function createCodeBatch(data: CodeBatchForm): Promise<CodeBatch> {
  return post<CodeBatch>('/asset-codes/batch', data)
}

export function fetchCodeBatches(params: CodeBatchQuery): Promise<PageResult<CodeBatch>> {
  return get<PageResult<CodeBatch>>('/asset-codes/batch', params)
}

export function generatePrintData(id: number): Promise<PrintItem[]> {
  return post<PrintItem[]>(`/asset-codes/batch/${id}/print`)
}

export function quickRegister(data: QuickRegisterForm): Promise<Asset> {
  return post<Asset>('/asset-codes/quick-register', data)
}
