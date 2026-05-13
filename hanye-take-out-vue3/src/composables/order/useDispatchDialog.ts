import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { CampusGraphVO, DispatchDetailVO } from '@/types/order'
import { getCampusGraphByOrderAPI, getDispatchDetailAPI, reassignDispatchAPI } from '@/api/order'

type UseDispatchDialogOptions = {
  getOrderId: () => number | undefined
  getDialogVisible: () => boolean
  getDialogOrderStatus: () => number
}

export const useDispatchDialog = (options: UseDispatchDialogOptions) => {
  const dispatchDetail = ref<DispatchDetailVO>()
  const dispatchLoading = ref(false)
  const reassignLoading = ref(false)
  const selectedRiderId = ref<number>()
  const campusGraph = ref<CampusGraphVO>()
  let graphRefreshTimer: ReturnType<typeof setInterval> | undefined
  let graphRefreshing = false

  const resetDispatchState = () => {
    dispatchDetail.value = undefined
    selectedRiderId.value = undefined
    campusGraph.value = undefined
    stopGraphAutoRefresh()
  }

  const canManualReassign = () => {
    return [2, 3, 4].includes(options.getDialogOrderStatus()) && ![2, 3].includes(Number(dispatchDetail.value?.dispatchStatus))
  }

  const loadDispatchDetail = async (id: number) => {
    dispatchLoading.value = true
    try {
      const res = await getDispatchDetailAPI(id)
      if (res.data.code === 0) {
        dispatchDetail.value = res.data.data
        selectedRiderId.value = dispatchDetail.value?.riderId
      } else {
        throw new Error(res.data.msg)
      }
    } catch (err) {
      console.error('加载派单详情失败：', err)
    } finally {
      dispatchLoading.value = false
    }
  }

  const loadCampusGraphByOrder = async (id: number) => {
    try {
      const res = await getCampusGraphByOrderAPI(id)
      if (res.data.code === 0) {
        campusGraph.value = res.data.data
      } else {
        throw new Error(res.data.msg)
      }
    } catch (err) {
      console.error('加载校园路网失败：', err)
      campusGraph.value = undefined
    }
  }

  const stopGraphAutoRefresh = () => {
    if (graphRefreshTimer) {
      clearInterval(graphRefreshTimer)
      graphRefreshTimer = undefined
    }
  }

  const startGraphAutoRefresh = () => {
    stopGraphAutoRefresh()
    if (!options.getOrderId()) {
      return
    }

    graphRefreshTimer = setInterval(async () => {
      if (!options.getDialogVisible() || !options.getOrderId()) {
        stopGraphAutoRefresh()
        return
      }
      if (graphRefreshing) {
        return
      }
      graphRefreshing = true
      try {
        await loadDispatchDetail(Number(options.getOrderId()))
        await loadCampusGraphByOrder(Number(options.getOrderId()))
      } catch (err) {
        console.error('派单详情自动刷新失败：', err)
      } finally {
        graphRefreshing = false
      }
    }, 10000)
  }

  const manualReassign = async () => {
    if (!options.getOrderId()) {
      return
    }
    if (!selectedRiderId.value) {
      ElMessage.warning('请先选择骑手')
      return
    }

    reassignLoading.value = true
    try {
      const res = await reassignDispatchAPI({
        orderId: Number(options.getOrderId()),
        riderId: Number(selectedRiderId.value),
      })
      if (res.data.code === 0) {
        ElMessage.success('改派成功')
        await loadDispatchDetail(Number(options.getOrderId()))
        await loadCampusGraphByOrder(Number(options.getOrderId()))
      } else {
        throw new Error(res.data.msg)
      }
    } catch (err) {
      console.error('人工改派失败：', err)
    } finally {
      reassignLoading.value = false
    }
  }

  return {
    dispatchDetail,
    dispatchLoading,
    reassignLoading,
    selectedRiderId,
    campusGraph,
    canManualReassign,
    resetDispatchState,
    loadDispatchDetail,
    loadCampusGraphByOrder,
    startGraphAutoRefresh,
    stopGraphAutoRefresh,
    manualReassign,
  }
}
