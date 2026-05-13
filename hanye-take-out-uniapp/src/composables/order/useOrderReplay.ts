import { computed, ref } from 'vue'
import type { Ref } from 'vue'

type ReplayPoint = {
  seq?: number
  nodeId?: number
  nodeName?: string
  reportTime?: string
}

export const useOrderReplay = (replayPoints: Ref<ReplayPoint[]>) => {
  const replayMode = ref(false)
  const replayIndex = ref(0)
  const replayPlaying = ref(false)
  let replayTimer: ReturnType<typeof setInterval> | undefined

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

  const syncReplayByPoints = () => {
    const points = replayPoints.value
    if (!points.length) {
      stopReplay()
      replayMode.value = false
      replayIndex.value = 0
      return
    }
    if (replayIndex.value > points.length - 1) {
      replayIndex.value = points.length - 1
    }
  }

  const startReplay = () => {
    if (!replayPoints.value.length || replayPlaying.value) {
      return
    }
    replayMode.value = true
    replayPlaying.value = true
    replayTimer = setInterval(() => {
      const next = replayIndex.value + 1
      if (next >= replayPoints.value.length) {
        stopReplay()
        return
      }
      replayIndex.value = next
    }, 1200)
  }

  const toggleReplay = () => {
    if (replayPlaying.value) {
      stopReplay()
      return
    }
    startReplay()
  }

  const resetReplay = () => {
    stopReplay()
    replayMode.value = true
    replayIndex.value = 0
  }

  const onReplaySliderChange = (event: any) => {
    if (!replayPoints.value.length) {
      return
    }
    stopReplay()
    replayMode.value = true
    const value = Number(event?.detail?.value || 0)
    const idx = Math.round((value / 100) * (replayPoints.value.length - 1))
    replayIndex.value = Math.max(0, Math.min(replayPoints.value.length - 1, idx))
  }

  return {
    replayMode,
    replayIndex,
    replayPlaying,
    currentReplayPoint,
    replayProgress,
    stopReplay,
    syncReplayByPoints,
    startReplay,
    toggleReplay,
    resetReplay,
    onReplaySliderChange,
  }
}
