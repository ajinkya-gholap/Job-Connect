import { apiClient } from './apiClient'
import type { AppInfo } from '../types/system'

export async function getSystemInfo(): Promise<AppInfo> {
  const response = await apiClient.get<AppInfo>('/system/info')
  return response.data
}