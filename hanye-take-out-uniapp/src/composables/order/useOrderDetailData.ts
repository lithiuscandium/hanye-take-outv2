import { reactive, ref } from 'vue'
import {
  cancelOrderAPI,
  getCampusGraphAPI,
  getCampusGraphByOrderAPI,
  getOrderAPI,
  getOrderTrackAPI,
  reOrderAPI,
  urgeOrderAPI,
} from '@/api/order'
import { cleanCartAPI } from '@/api/cart'
import type { CampusGraphVO, OrderTrackVO, OrderVO } from '@/types/order'

type UseOrderDetailDataOptions = {
  onTrackChanged?: () => void
}

const createDefaultOrder = (): OrderVO => ({
  id: 0,
  number: '',
  status: 0,
  userId: 0,
  addressBookId: 0,
  orderTime: new Date(),
  orderDetailList: [],
})

const createDefaultTrack = (): OrderTrackVO => ({
  orderId: 0,
  dispatchStatus: -1,
  routePoints: [],
  replayPoints: [],
})

export const useOrderDetailData = (options: UseOrderDetailDataOptions = {}) => {
  const order = reactive<OrderVO>(createDefaultOrder())
  const track = reactive<OrderTrackVO>(createDefaultTrack())
  const campusGraph = ref<CampusGraphVO>()

  let trackTimer: ReturnType<typeof setInterval> | undefined
  let trackRefreshing = false

  const getOrderDetail = async () => {
    const res = await getOrderAPI(order.id as number)
    if (res.code === 0 && res.data) {
      const safeData = {
        ...res.data,
        orderDetailList: res.data.orderDetailList || [],
      }
      Object.assign(order, createDefaultOrder(), safeData)
    }
  }

  const getOrderTrack = async () => {
    const res = await getOrderTrackAPI(order.id as number)
    if (res.code === 0 && res.data) {
      Object.assign(track, createDefaultTrack(), res.data)
      options.onTrackChanged?.()
    }
  }

  const getCampusGraph = async () => {
    try {
      const res = await getCampusGraphByOrderAPI(order.id as number)
      if (res.code === 0 && res.data && (res.data.nodes || []).length) {
        campusGraph.value = res.data
        return
      }
    } catch (err) {
      console.error('按订单查询路网失败，尝试回退全量路网：', err)
    }

    try {
      const fallbackRes = await getCampusGraphAPI()
      if (fallbackRes.code === 0) {
        campusGraph.value = fallbackRes.data
      }
    } catch (err) {
      console.error('查询全量路网失败：', err)
    }
  }

  const refreshOrderBundle = async () => {
    await getOrderDetail()
    await getOrderTrack()
    await getCampusGraph()
  }

  const stopTrackTimer = () => {
    if (trackTimer) {
      clearInterval(trackTimer)
      trackTimer = undefined
    }
  }

  const startTrackTimer = (intervalMs = 5000) => {
    stopTrackTimer()
    trackTimer = setInterval(async () => {
      if (trackRefreshing) {
        return
      }
      trackRefreshing = true
      try {
        await getOrderTrack()
        await getCampusGraph()
        await getOrderDetail()
        if (order.status !== 4) {
          stopTrackTimer()
        }
      } catch (err) {
        console.error('订单轨迹自动刷新失败：', err)
      } finally {
        trackRefreshing = false
      }
    }, intervalMs)
  }

  const initOrderDetail = async (orderId: number) => {
    order.id = orderId
    await refreshOrderBundle()
    if (order.status === 4) {
      startTrackTimer()
    }
  }

  const disposeOrderDetail = () => {
    stopTrackTimer()
  }

  const cancelOrder = async () => {
    const res = await cancelOrderAPI(order.id as number)
    if (res.code === 0) {
      uni.showToast({
        title: '订单已取消',
        icon: 'none',
      })
    } else {
      uni.showModal({
        title: '提示',
        content: '商家已接单，欲取消订单请与商家联系！',
        showCancel: false,
      })
    }

    await refreshOrderBundle()
    if (order.status !== 4) {
      stopTrackTimer()
    }
  }

  const urgeOrder = async (afterUrge?: () => void) => {
    const res = await urgeOrderAPI(order.id as number)
    if (res.code === 0) {
      afterUrge?.()
    }
    await getOrderTrack()
    await getCampusGraph()
  }

  const reOrder = async () => {
    await cleanCartAPI()
    await reOrderAPI(order.id as number)
    stopTrackTimer()
    uni.redirectTo({
      url: '/pages/order/order',
    })
  }

  const payOrder = async (countdownStore: any) => {
    if (countdownStore.timer !== undefined) {
      clearInterval(countdownStore.timer)
      countdownStore.timer = undefined
    }

    stopTrackTimer()
    uni.redirectTo({
      url:
        '/pages/pay/pay?orderId=' +
        order.id +
        '&orderNumber=' +
        order.number +
        '&orderAmount=' +
        order.amount +
        '&orderTime=' +
        order.orderTime,
    })
  }

  const formatEta = (etaSec?: number) => {
    if (etaSec === undefined || etaSec === null) {
      return '--'
    }
    const minutes = Math.floor(etaSec / 60)
    const seconds = etaSec % 60
    return `${minutes}分${seconds}秒`
  }

  return {
    order,
    track,
    campusGraph,
    getOrderDetail,
    getOrderTrack,
    getCampusGraph,
    refreshOrderBundle,
    startTrackTimer,
    stopTrackTimer,
    initOrderDetail,
    disposeOrderDetail,
    cancelOrder,
    urgeOrder,
    reOrder,
    payOrder,
    formatEta,
  }
}
