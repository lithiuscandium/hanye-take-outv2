import { http } from '@/utils/http'
import type { CampusGraphVO } from '@/types/order'
import type { RiderBill, RiderIncomeSummary, RiderOption, RiderReplayPoint, RiderTask } from '@/types/rider'
import type { Login } from '@/types/login'

export const getRiderLoginOptionsAPI = () => {
  return http<RiderOption[]>({
    url: '/rider/auth/options',
    method: 'GET',
  })
}

export const riderLoginAPI = (code: string, riderId: number, bindCode?: string) => {
  return http<Login>({
    url: '/rider/auth/login',
    method: 'POST',
    data: { code, riderId, bindCode },
  })
}

export const updateRiderOnlineAPI = (online: number, currentNodeId?: number) => {
  return http({
    url: `/rider/task/online/${online}`,
    method: 'PUT',
    data: currentNodeId ? { currentNodeId } : {},
  })
}

export const getRiderPendingTasksAPI = () => {
  return http<RiderTask[]>({
    url: '/rider/task/pending',
    method: 'GET',
  })
}

export const getRiderMyTasksAPI = () => {
  return http<RiderTask[]>({
    url: '/rider/task/mine',
    method: 'GET',
  })
}

export const getRiderTaskDetailAPI = (orderId: number) => {
  return http<RiderTask>({
    url: `/rider/task/${orderId}`,
    method: 'GET',
  })
}

export const updateRiderTaskActionAPI = (orderId: number, action: string) => {
  return http({
    url: `/rider/task/${orderId}/action`,
    method: 'PUT',
    data: { action },
  })
}

export const reportRiderLocationAPI = (params: { orderId?: number, currentNodeId: number }) => {
  return http({
    url: '/rider/task/location/report',
    method: 'POST',
    data: params,
  })
}

export const getRiderSpeedAPI = () => {
  return http<number>({
    url: '/rider/task/speed',
    method: 'GET',
  })
}

export const updateRiderSpeedAPI = (speedMps: number) => {
  const safeSpeed = Number(speedMps || 0).toFixed(2)
  return http({
    url: `/rider/task/speed?speedMps=${encodeURIComponent(safeSpeed)}`,
    method: 'PUT',
  })
}

export const getRiderCampusGraphByOrderAPI = (orderId: number) => {
  return http<CampusGraphVO>({
    url: `/rider/campus/graph/order/${orderId}`,
    method: 'GET',
  })
}

export const getRiderCampusGraphAPI = () => {
  return http<CampusGraphVO>({
    url: '/rider/campus/graph',
    method: 'GET',
  })
}

export const getRiderIncomeSummaryAPI = () => {
  return http<RiderIncomeSummary>({
    url: '/rider/task/income/summary',
    method: 'GET',
  })
}

export const getRiderBillHistoryAPI = (limit = 30) => {
  return http<RiderBill[]>({
    url: '/rider/task/income/history',
    method: 'GET',
    data: { limit },
  })
}

export const getRiderOrderReplayAPI = (orderId: number) => {
  return http<RiderReplayPoint[]>({
    url: `/rider/task/${orderId}/replay`,
    method: 'GET',
  })
}
