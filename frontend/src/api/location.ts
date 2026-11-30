import { get, post, put, del } from '@/utils/request'
import type { LocationForm, LocationNode } from '@/types/location'

export function fetchLocationTree(): Promise<LocationNode[]> {
  return get<LocationNode[]>('/locations/tree')
}

export function fetchLocations(): Promise<LocationNode[]> {
  return get<LocationNode[]>('/locations')
}

export function createLocation(data: LocationForm): Promise<LocationNode> {
  return post<LocationNode>('/locations', data)
}

export function updateLocation(id: number, data: LocationForm): Promise<LocationNode> {
  return put<LocationNode>(`/locations/${id}`, data)
}

export function deleteLocation(id: number): Promise<void> {
  return del<void>(`/locations/${id}`)
}
