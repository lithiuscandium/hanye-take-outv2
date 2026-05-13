import { computed, ref } from 'vue'
import type { Ref } from 'vue'
import type { CampusGraphVO } from '@/types/order'
import type { RiderTask } from '@/types/rider'
import {
  getRiderCampusGraphAPI,
  getRiderCampusGraphByOrderAPI,
  getRiderMyTasksAPI,
  getRiderPendingTasksAPI,
  getRiderTaskDetailAPI,
  updateRiderTaskActionAPI,
} from '@/api/rider'

type OpenTaskOptions = {
  beforeOpen?: () => void
}

type ActionOptions = {
  afterAction?: () => Promise<void>
}

export const useRiderTasks = () => {
  const pendingTasks = ref<RiderTask[]>([])
  const myTasks = ref<RiderTask[]>([])
  const taskDetail = ref<RiderTask>()
  const campusGraph = ref<CampusGraphVO>()
  const selectedOrderId = ref<number>()

  let refreshTimer: ReturnType<typeof setInterval> | undefined
  let refreshing = false

  const currentTask = computed(() => {
    const delivering = myTasks.value.find((task) => Number(task.dispatchStatus) === 1)
    if (delivering) {
      return delivering
    }
    return myTasks.value[0]
  })

  const nextTask = computed(() => {
    if (!currentTask.value?.orderId) {
      return myTasks.value[0]
    }
    return myTasks.value.find((task) => Number(task.orderId) !== Number(currentTask.value?.orderId))
  })

  const dispatchStatusText = (status?: number) => {
    if (status === 0) return '已分配'
    if (status === 1) return '配送中'
    if (status === 2) return '已完成'
    if (status === 3) return '已取消'
    return '未知'
  }

  const loadTasks = async () => {
    const [pendingRes, myRes] = await Promise.all([
      getRiderPendingTasksAPI(),
      getRiderMyTasksAPI(),
    ])
    if (pendingRes.code === 0) {
      pendingTasks.value = pendingRes.data || []
    }
    if (myRes.code === 0) {
      myTasks.value = myRes.data || []
    }
    if (!selectedOrderId.value) {
      const fallbackId = Number(currentTask.value?.orderId || pendingTasks.value[0]?.orderId || 0)
      selectedOrderId.value = fallbackId || undefined
    }
  }

  const loadTaskDetail = async (orderId?: number) => {
    if (!orderId) {
      taskDetail.value = undefined
      await loadBaseGraph()
      return
    }

    const [detailRes, graphRes] = await Promise.all([
      getRiderTaskDetailAPI(orderId),
      getRiderCampusGraphByOrderAPI(orderId),
    ])

    if (detailRes.code === 0) {
      taskDetail.value = detailRes.data
    }
    if (graphRes.code === 0) {
      campusGraph.value = graphRes.data
    }
  }

  const reloadSelectedTask = async () => {
    if (!selectedOrderId.value) {
      return
    }
    await loadTaskDetail(Number(selectedOrderId.value))
  }

  const openTask = async (task: RiderTask, options?: OpenTaskOptions) => {
    if (!task.orderId) {
      return
    }
    options?.beforeOpen?.()
    selectedOrderId.value = Number(task.orderId)
    await loadTaskDetail(Number(task.orderId))
  }

  const doAction = async (action: string, options?: ActionOptions) => {
    if (!taskDetail.value?.orderId) {
      return
    }
    const orderId = Number(taskDetail.value.orderId)
    await updateRiderTaskActionAPI(orderId, action)
    await loadTasks()
    await loadTaskDetail(orderId)
    await options?.afterAction?.()
  }

  const loadGraphByOrder = async (orderId: number) => {
    const graphRes = await getRiderCampusGraphByOrderAPI(orderId)
    if (graphRes.code === 0) {
      campusGraph.value = graphRes.data
    }
  }

  const loadBaseGraph = async () => {
    const graphRes = await getRiderCampusGraphAPI()
    if (graphRes.code === 0) {
      campusGraph.value = graphRes.data
    }
  }

  const startTaskAutoRefresh = (intervalMs = 10000) => {
    stopTaskAutoRefresh()
    refreshTimer = setInterval(async () => {
      if (refreshing) {
        return
      }
      refreshing = true
      try {
        await loadTasks()
        if (selectedOrderId.value) {
          await loadTaskDetail(Number(selectedOrderId.value))
        } else {
          await loadBaseGraph()
        }
      } catch (err) {
        console.error('骑手任务自动刷新失败：', err)
      } finally {
        refreshing = false
      }
    }, intervalMs)
  }

  const stopTaskAutoRefresh = () => {
    if (refreshTimer) {
      clearInterval(refreshTimer)
      refreshTimer = undefined
    }
  }

  return {
    pendingTasks,
    myTasks,
    taskDetail,
    campusGraph,
    selectedOrderId,
    currentTask,
    nextTask,
    dispatchStatusText,
    loadTasks,
    loadTaskDetail,
    reloadSelectedTask,
    openTask,
    doAction,
    loadGraphByOrder,
    loadBaseGraph,
    startTaskAutoRefresh,
    stopTaskAutoRefresh,
  }
}
