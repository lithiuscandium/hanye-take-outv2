import type { CampusGraphVO } from '@/types/order'

export type RiderOption = {
  riderId: number
  riderName: string
  riderPhone: string
  online: number
  needBind: number
}

export type RiderTask = Partial<{
  orderId: number
  orderNumber: string
  orderStatus: number
  dispatchStatus: number
  riderId: number
  riderName: string
  riderPhone: string
  shopName: string
  shopAddress: string
  shopPhone: string
  userName: string
  userPhone: string
  consignee: string
  deliveryAddress: string
  remark: string
  etaSec: number
  progressIndex: number
  totalPoints: number
  shopNodeId: number
  dropoffNodeId: number
  assignTime: string
  routeNodeIds: number[]
}>

export type RiderTaskBundle = {
  pending: RiderTask[]
  mine: RiderTask[]
  detail?: RiderTask
  graph?: CampusGraphVO
}

export type RiderIncomeSummary = Partial<{
  todayOrderCount: number
  todayOrderAmount: number
  todayIncome: number
  totalOrderCount: number
  totalOrderAmount: number
  totalIncome: number
}>

export type RiderBill = Partial<{
  orderId: number
  orderNumber: string
  orderAmount: number
  incomeAmount: number
  deliveryTime: string
}>

export type RiderReplayPoint = Partial<{
  seq: number
  nodeId: number
  nodeName: string
  lng: number
  lat: number
  reportTime: string
}>
