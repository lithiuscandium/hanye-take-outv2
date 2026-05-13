import { computed, ref } from 'vue'
import type { RiderReplayPoint } from '@/types/rider'
import { getRiderOrderReplayAPI } from '@/api/rider'

type UseRiderReplayOptions = {
  loadOrderContext: (orderId: number) => Promise<void>
  resolveOrderNumber?: () => string | undefined
  replayIntervalMs?: number
}

export const useRiderReplay = (options: UseRiderReplayOptions) => {
  const replayMode = ref(false)
  const replayOrderId = ref<number>()
  const replayOrderNumber = ref('')
  const replayPoints = ref<RiderReplayPoint[]>([])
  const replayIndex = ref(0)
  const replayPlaying = ref(false)

  let replayTimer: ReturnType<typeof setInterval> | undefined

  const replayIntervalMs = options.replayIntervalMs || 1200

  const currentReplayPoint = computed(() => replayPoints.value[replayIndex.value])

  const replayProgress = computed(() => {
    if (replayPoints.value.length <= 1) {
      return 0
    }
    return Math.round((replayIndex.value / (replayPoints.value.length - 1)) * 100)
  })

  const stopReplay = () => {
    replayPlaying.value = false
    if (replayTimer) {
      clearInterval(replayTimer)
      replayTimer = undefined
    }
  }

  const startReplay = () => {
    if (!replayPoints.value.length || replayPlaying.value) {
      return
    }
    replayPlaying.value = true
    replayTimer = setInterval(() => {
      if (!replayPoints.value.length) {
        stopReplay()
        return
      }
      const next = replayIndex.value + 1
      if (next >= replayPoints.value.length) {
        stopReplay()
        return
      }
      replayIndex.value = next
    }, replayIntervalMs)
  }

  const toggleReplay = () => {
    if (!replayPoints.value.length) {
      return
    }
    if (replayPlaying.value) {
      stopReplay()
      return
    }
    startReplay()
  }

  const resetReplay = () => {
    stopReplay()
    replayIndex.value = 0
  }

  const closeReplay = () => {
    stopReplay()
    replayMode.value = false
    replayOrderId.value = undefined
    replayOrderNumber.value = ''
    replayPoints.value = []
    replayIndex.value = 0
  }

  const onReplaySliderChange = (event: any) => {
    if (!replayPoints.value.length) {
      return
    }
    stopReplay()
    const value = Number(event?.detail?.value || 0)
    const idx = Math.round((value / 100) * (replayPoints.value.length - 1))
    replayIndex.value = Math.max(0, Math.min(replayPoints.value.length - 1, idx))
  }

  const openReplay = async (orderId: number) => {
    replayMode.value = true
    replayOrderId.value = orderId
    replayIndex.value = 0
    stopReplay()
    try {
      const [replayRes] = await Promise.all([
        getRiderOrderReplayAPI(orderId),
        options.loadOrderContext(orderId),
      ])

      if (replayRes.code === 0) {
        replayPoints.value = replayRes.data || []
      } else {
        replayPoints.value = []
      }

      replayOrderNumber.value = String(options.resolveOrderNumber?.() || '')

      if (!replayPoints.value.length) {
        uni.showToast({ title: '暂无可回放轨迹', icon: 'none' })
      }
    } catch (err) {
      replayPoints.value = []
      console.error('骑手轨迹回放加载失败：', err)
      uni.showToast({ title: '回放加载失败，请稍后重试', icon: 'none' })
    }
  }

  const openReplayByBill = async (orderId?: number) => {
    if (!orderId) {
      return
    }
    await openReplay(Number(orderId))
  }

  return {
    replayMode,
    replayOrderId,
    replayOrderNumber,
    replayPoints,
    replayIndex,
    replayPlaying,
    currentReplayPoint,
    replayProgress,
    openReplay,
    openReplayByBill,
    toggleReplay,
    resetReplay,
    closeReplay,
    onReplaySliderChange,
    stopReplay,
  }
}
