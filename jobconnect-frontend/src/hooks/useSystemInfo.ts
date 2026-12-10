import { useQuery } from '@tanstack/react-query'
import { getSystemInfo } from '../services/systemService'

export function useSystemInfo() {
  return useQuery({
    queryKey: ['system-info'],
    queryFn: getSystemInfo,
  })
}