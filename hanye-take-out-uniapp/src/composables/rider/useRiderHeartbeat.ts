import { ref, watch } from 'vue'
import type { Ref } from 'vue'
import type { CampusGraphVO, CampusGraphEdgeVO } from '@/types/order'
import type { RiderTask } from '@/types/rider'
import { reportRiderLocationAPI, updateRiderOnlineAPI } from '@/api/rider'

type UseRiderHeartbeatOptions = {
  taskDetail: Ref<RiderTask | undefined>
  campusGraph: Ref<CampusGraphVO | undefined>
  refreshGraphByOrder: (orderId: number) => Promise<void>
}

export const useRiderHeartbeat = (options: UseRiderHeartbeatOptions) => {
  const DEFAULT_SEGMENT_DISTANCE_M = 200
  const MIN_SPEED_MPS = 0.5

  const online = ref(0)
  const speedMps = ref(4)
  const simulateIndex = ref(0)
  const simulateDistanceM = ref(0)
  const heartbeatIntervalMs = ref(4000)
  let heartbeatTimer: ReturnType<typeof setInterval> | undefined
  let reporting = false

  const normalizeSpeedMps = (raw: number) => {
    const value = Number(raw)
    if (!Number.isFinite(value)) {
      return 4
    }
    return Math.max(MIN_SPEED_MPS, Math.round(value * 100) / 100)
  }

  const setSpeedMps = (next: number) => {
    speedMps.value = normalizeSpeedMps(next)
  }

  const setOnlineStatus = (next: number) => {
    online.value = Number(next) === 1 ? 1 : 0
  }

  const resolveRoute = () => {
    const detail = options.taskDetail.value
    return (options.campusGraph.value?.routeNodeIds || detail?.routeNodeIds || [])
      .map((id) => Number(id))
      .filter((id) => Number.isFinite(id) && id > 0)
  }

  const buildEdgeDistanceMap = () => {
    const map = new Map<string, number>()
    ;(options.campusGraph.value?.edges || []).forEach((edge: CampusGraphEdgeVO) => {
      const from = Number(edge.fromNodeId || 0)
      const to = Number(edge.toNodeId || 0)
      if (from <= 0 || to <= 0) {
        return
      }
      const distance = Math.max(1, Number(edge.distanceM || DEFAULT_SEGMENT_DISTANCE_M))
      const key = `${from}-${to}`
      const exists = map.get(key)
      if (exists === undefined || distance < exists) {
        map.set(key, distance)
      }
    })
    return map
  }

  const resolveSegmentDistanceM = (from: number, to: number, edgeDistanceMap: Map<string, number>) => {
    const direct = edgeDistanceMap.get(`${from}-${to}`)
    if (direct !== undefined) {
      return direct
    }
    const reverse = edgeDistanceMap.get(`${to}-${from}`)
    if (reverse !== undefined) {
      return reverse
    }
    return DEFAULT_SEGMENT_DISTANCE_M
  }

  const sumDistanceUntilIndex = (route: number[], progressIndex: number, edgeDistanceMap: Map<string, number>) => {
    if (route.length < 2) {
      return 0
    }
    const safeIndex = Math.max(0, Math.min(progressIndex, route.length - 1))
    let total = 0
    for (let i = 0; i < safeIndex; i++) {
      total += resolveSegmentDistanceM(route[i], route[i + 1], edgeDistanceMap)
    }
    return total
  }

  const resolveIndexByDistance = (route: number[], distanceM: number, edgeDistanceMap: Map<string, number>) => {
    if (route.length < 2) {
      return 0
    }
    const traveled = Math.max(0, distanceM)
    let acc = 0
    let idx = 0
    for (let i = 0; i < route.length - 1; i++) {
      const segment = resolveSegmentDistanceM(route[i], route[i + 1], edgeDistanceMap)
      if (traveled + 1e-6 >= acc + segment) {
        idx = i + 1
        acc += segment
      } else {
        break
      }
    }
    return idx
  }

  const syncProgressIndex = () => {
    const detail = options.taskDetail.value
    if (!detail) {
      simulateIndex.value = 0
      simulateDistanceM.value = 0
      return
    }
    const route = resolveRoute()
    const edgeDistanceMap = buildEdgeDistanceMap()
    simulateIndex.value = Number(detail.progressIndex || 0)
    simulateDistanceM.value = sumDistanceUntilIndex(route, simulateIndex.value, edgeDistanceMap)
  }

  watch(
    () => [options.taskDetail.value?.orderId, options.taskDetail.value?.progressIndex, options.campusGraph.value?.routeNodeIds],
    () => {
      syncProgressIndex()
    },
    { deep: true }
  )

  const updateOnline = async (nextOnline: number, currentNodeId?: number) => {
    if (nextOnline === 1 && !currentNodeId) {
      throw new Error('开启在线接单前请先选择当前位置节点')
    }
    await updateRiderOnlineAPI(nextOnline, nextOnline === 1 ? Number(currentNodeId) : undefined)
    online.value = nextOnline
  }

  const resolveErrorMessage = (err: any) => {
    const msg = err?.data?.msg || err?.message
    if (typeof msg === 'string' && msg.trim()) {
      return msg
    }
    return '状态切换失败，请稍后重试'
  }

  const toggleOnline = async (event: any, currentNodeId?: number) => {
    const checked = !!event?.detail?.value
    const nextOnline = checked ? 1 : 0
    if (nextOnline === 1 && !currentNodeId) {
      uni.showToast({ title: '请先选择上线位置节点', icon: 'none' })
      return
    }
    try {
      await updateOnline(nextOnline, currentNodeId)
    } catch (err) {
      uni.showToast({ title: resolveErrorMessage(err), icon: 'none' })
      console.error('切换骑手在线状态失败：', err)
    }
  }

  const heartbeatReport = async () => {
    if (reporting) {
      return
    }
    reporting = true
    try {
      if (online.value !== 1) {
        return
      }

      const detail = options.taskDetail.value
      if (!detail?.orderId) {
        return
      }

      const orderId = Number(detail.orderId)
      const route = resolveRoute()
      if (!route.length) {
        return
      }

      const status = Number(detail.dispatchStatus || 0)
      const edgeDistanceMap = buildEdgeDistanceMap()
      if (status === 1) {
        const intervalSec = Math.max(1, heartbeatIntervalMs.value / 1000)
        simulateDistanceM.value += speedMps.value * intervalSec
        simulateIndex.value = resolveIndexByDistance(route, simulateDistanceM.value, edgeDistanceMap)
      }

      if (status === 0 && detail.progressIndex !== undefined) {
        simulateIndex.value = Number(detail.progressIndex || 0)
        simulateDistanceM.value = sumDistanceUntilIndex(route, simulateIndex.value, edgeDistanceMap)
      }

      const safeIdx = Math.max(0, Math.min(simulateIndex.value, route.length - 1))
      const nodeId = route[safeIdx]

      await reportRiderLocationAPI({
        orderId,
        currentNodeId: nodeId,
      })
      await options.refreshGraphByOrder(orderId)
    } catch (err) {
      console.error('骑手位置心跳上报失败：', err)
    } finally {
      reporting = false
    }
  }

  const startHeartbeat = (intervalMs = 4000) => {
    stopHeartbeat()
    heartbeatIntervalMs.value = Math.max(1000, intervalMs)
    heartbeatTimer = setInterval(async () => {
      await heartbeatReport()
    }, heartbeatIntervalMs.value)
  }

  const stopHeartbeat = () => {
    if (heartbeatTimer) {
      clearInterval(heartbeatTimer)
      heartbeatTimer = undefined
    }
  }

  return {
    online,
    speedMps,
    simulateIndex,
    syncProgressIndex,
    setSpeedMps,
    setOnlineStatus,
    updateOnline,
    toggleOnline,
    heartbeatReport,
    startHeartbeat,
    stopHeartbeat,
  }
}
