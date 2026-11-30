import { get, post, put, del } from '@/utils/request'
import type { PageResult } from '@/types/common'
import type {
  Asset,
  AssetCategory,
  AssetForm,
  AssetQuery,
  AssetStatusLog,
  AssetStatusUpdate,
} from '@/types/asset'

export function fetchAssets(params: AssetQuery): Promise<PageResult<Asset>> {
  return get<PageResult<Asset>>('/assets', params)
}

export function getAsset(id: number): Promise<Asset> {
  return get<Asset>(`/assets/${id}`)
}

export function createAsset(data: AssetForm): Promise<Asset> {
  return post<Asset>('/assets', data)
}

export function updateAsset(id: number, data: AssetForm): Promise<Asset> {
  return put<Asset>(`/assets/${id}`, data)
}

export function deleteAsset(id: number): Promise<void> {
  return del<void>(`/assets/${id}`)
}

export function batchDeleteAssets(ids: number[]): Promise<void> {
  return del<void>('/assets/batch', { ids })
}

export function uploadAssetImage(id: number, file: File): Promise<{ url: string }> {
  const form = new FormData()
  form.append('file', file)
  return post<{ url: string }>(`/assets/${id}/image`, form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

export function updateAssetStatus(id: number, data: AssetStatusUpdate): Promise<void> {
  return put<void>(`/assets/${id}/status`, data)
}

export function fetchCategories(): Promise<AssetCategory[]> {
  return get<AssetCategory[]>('/assets/categories')
}

export function createCategory(data: Partial<AssetCategory>): Promise<AssetCategory> {
  return post<AssetCategory>('/assets/categories', data)
}

export function updateCategory(id: number, data: Partial<AssetCategory>): Promise<AssetCategory> {
  return put<AssetCategory>(`/assets/categories/${id}`, data)
}

export function deleteCategory(id: number): Promise<void> {
  return del<void>(`/assets/categories/${id}`)
}

export function updateBizAssetStatus(assetId: number, data: AssetStatusUpdate): Promise<void> {
  return put<void>(`/asset-status/${assetId}`, data)
}

export function fetchAssetStatusLogs(assetId: number): Promise<AssetStatusLog[]> {
  return get<AssetStatusLog[]>(`/asset-status/${assetId}/logs`)
}
