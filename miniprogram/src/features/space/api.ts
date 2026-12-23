import { request } from '@/core/request'

export interface SpaceSummary { id: string, spaceName: string, memberCount: number, deviceCount: number }
export interface SpaceDevice { deviceIdentification: string, deviceName?: string, productName?: string, connectStatus?: number }
export interface SpaceDetail { id: string, spaceName: string, devices: SpaceDevice[] }

export const fetchSpaces = () => request<SpaceSummary[]>('GET', '/mobile/space')
export const fetchSpace = (id: string) => request<SpaceDetail>('GET', `/mobile/space/${id}`)
