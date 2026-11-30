import type { LocationType } from './common'

export interface LocationNode {
  id: number
  parentId: number | null
  locationCode: string
  locationName: string
  locationType: LocationType
  sort: number
  status: number
  children?: LocationNode[]
}

export interface LocationForm {
  id?: number
  parentId: number | null
  locationCode: string
  locationName: string
  locationType: LocationType
  sort: number
  status: number
}
