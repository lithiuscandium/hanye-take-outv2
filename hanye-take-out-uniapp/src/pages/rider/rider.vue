<template>
  <view class="page">
    <view class="white_box">
      <view class="profile_head">
        <view>
          <view class="title">骑手工作台</view>
          <view class="sub">{{ riderName }} {{ riderPhone ? `｜${riderPhone}` : '' }}</view>
        </view>
        <view class="actions">
          <view class="online_wrap">
            <text class="online_txt">{{ online === 1 ? '在线接单' : '离线休息' }}</text>
            <switch
              :checked="online === 1"
              :disabled="onlineToggleDisabled"
              color="#16a34a"
              @change="handleToggleOnline"
            />
          </view>
          <view class="logout_btn" @tap="logout">退出登录</view>
        </view>
      </view>

      <view class="online_node_wrap">
        <view class="online_node_label">上线位置（路网节点）</view>
        <picker mode="selector" :range="onlineNodeLabels" :value="onlineNodeIndex" @change="handleOnlineNodeChange">
          <view class="online_node_picker">
            {{ selectedOnlineNodeLabel || '请选择当前位置节点（上线前必选）' }}
          </view>
        </picker>
        <view class="online_node_tip" v-if="online === 0 && onlineToggleDisabled">请先选择上线位置，再开启在线接单</view>
      </view>

      <view class="speed_wrap">
        <view class="speed_label">
          骑手速度（m/s）
          <text class="speed_hint">当前 {{ speedMps.toFixed(2) }} m/s（约 {{ (speedMps * 3.6).toFixed(1) }} km/h）</text>
        </view>
        <view class="speed_actions">
          <input
            class="speed_input"
            type="digit"
            v-model="speedDraft"
            placeholder="请输入 0.50~12.00"
          />
          <view class="speed_btn" :class="{ disabled: savingSpeed }" @tap="applySpeed">
            {{ savingSpeed ? '保存中...' : '保存速度' }}
          </view>
        </view>
      </view>
    </view>

    <view class="white_box">
      <rider-income-panel :summary="incomeSummary" />
    </view>

    <view class="white_box">
      <rider-task-list
        title="待接单列表"
        mode="pending"
        :tasks="pendingTasks"
        :selected-order-id="selectedOrderId"
        empty-text="当前没有待接单"
        @select="handleOpenTask"
      />
    </view>

    <view class="white_box">
      <rider-task-list
        title="我的任务"
        mode="mine"
        :tasks="myTasks"
        :selected-order-id="selectedOrderId"
        :current-order-number="currentTask?.orderNumber"
        :next-order-number="nextTask?.orderNumber"
        @select="handleOpenTask"
      />
    </view>

    <view class="white_box" v-if="taskDetail">
      <rider-task-detail
        :detail="taskDetail"
        :route-text="taskRouteText"
        @call-shop="callPhone"
        @call-user="callPhone"
        @navigate="openNavigation"
        @action="handleAction"
      />
    </view>

    <view class="white_box" v-if="online === 1">
      <campus-graph-canvas title="配送路网与当前位置" :graph="displayGraph" :height-rpx="520" />
    </view>
    <view class="white_box" v-else>
      <view class="offline_graph_tip">骑手离线时不显示路网，开启在线接单后自动展示。</view>
    </view>

    <view class="white_box" v-if="replayPoints.length">
      <rider-replay-panel
        :order-label="replayOrderNumber || String(replayOrderId || '')"
        :points="replayPoints"
        :current-point="currentReplayPoint"
        :progress="replayProgress"
        :playing="replayPlaying"
        @toggle="toggleReplay"
        @reset="resetReplay"
        @close="closeReplay"
        @slider-change="onReplaySliderChange"
      />
    </view>

    <view class="white_box">
      <rider-bill-list :bills="billHistory" @replay="openReplayByBill" />
    </view>
  </view>
</template>

<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onShow, onUnload } from '@dcloudio/uni-app'
import CampusGraphCanvas from '@/components/campus/CampusGraphCanvas.vue'
import RiderIncomePanel from '@/components/rider/RiderIncomePanel.vue'
import RiderTaskList from '@/components/rider/RiderTaskList.vue'
import RiderTaskDetail from '@/components/rider/RiderTaskDetail.vue'
import RiderReplayPanel from '@/components/rider/RiderReplayPanel.vue'
import RiderBillList from '@/components/rider/RiderBillList.vue'
import { getRiderLoginOptionsAPI, getRiderSpeedAPI, updateRiderSpeedAPI } from '@/api/rider'
import { useUserStore } from '@/stores/modules/user'
import type { CampusGraphVO } from '@/types/order'
import type { RiderTask } from '@/types/rider'
import { useRiderTasks } from '@/composables/rider/useRiderTasks'
import { useRiderIncome } from '@/composables/rider/useRiderIncome'
import { useRiderReplay } from '@/composables/rider/useRiderReplay'
import { useRiderHeartbeat } from '@/composables/rider/useRiderHeartbeat'
import { openMapLocation, quickCallPhone } from '@/utils/client'

const userStore = useUserStore()

const {
  pendingTasks,
  myTasks,
  taskDetail,
  campusGraph,
  selectedOrderId,
  currentTask,
  nextTask,
  loadTasks,
  loadTaskDetail,
  openTask,
  doAction,
  loadGraphByOrder,
  loadBaseGraph,
  startTaskAutoRefresh,
  stopTaskAutoRefresh,
} = useRiderTasks()

const {
  incomeSummary,
  billHistory,
  loadIncomeAndBills,
} = useRiderIncome()

const {
  online,
  speedMps,
  updateOnline,
  toggleOnline,
  syncProgressIndex,
  setSpeedMps,
  setOnlineStatus,
  startHeartbeat,
  stopHeartbeat,
} = useRiderHeartbeat({
  taskDetail,
  campusGraph,
  refreshGraphByOrder: loadGraphByOrder,
})

const {
  replayMode,
  replayOrderId,
  replayOrderNumber,
  replayPoints,
  replayPlaying,
  currentReplayPoint,
  replayProgress,
  openReplayByBill,
  toggleReplay,
  resetReplay,
  closeReplay,
  onReplaySliderChange,
  stopReplay,
} = useRiderReplay({
  loadOrderContext: async (orderId: number) => {
    selectedOrderId.value = orderId
    await loadTaskDetail(orderId)
    syncProgressIndex()
  },
  resolveOrderNumber: () => String(taskDetail.value?.orderNumber || ''),
})

const riderName = computed(() => userStore.profile?.riderName || '骑手')
const riderPhone = computed(() => userStore.profile?.riderPhone || '')
const speedDraft = ref('4.00')
const savingSpeed = ref(false)
const onlineNodeId = ref<number>()
const onlineNodeIndex = ref(0)

const onlineNodeOptions = computed(() => {
  const map = new Map<number, string>()
  ;(campusGraph.value?.nodes || []).forEach((node) => {
    const nodeId = Number(node.nodeId || 0)
    if (!Number.isFinite(nodeId) || nodeId <= 0) {
      return
    }
    const name = String(node.name || `节点${nodeId}`)
    if (!map.has(nodeId)) {
      map.set(nodeId, name)
    }
  })
  return Array.from(map.entries())
    .sort((a, b) => a[0] - b[0])
    .map(([nodeId, name]) => ({ nodeId, name }))
})

const onlineNodeLabels = computed(() => onlineNodeOptions.value.map((item) => `${item.name}（#${item.nodeId}）`))

const selectedOnlineNodeLabel = computed(() => {
  if (!onlineNodeId.value) {
    return ''
  }
  const target = onlineNodeOptions.value.find((item) => item.nodeId === Number(onlineNodeId.value))
  return target ? `${target.name}（#${target.nodeId}）` : ''
})

const onlineToggleDisabled = computed(() => online.value !== 1 && !onlineNodeId.value)

const syncRiderOnlineStatus = async () => {
  try {
    const res = await getRiderLoginOptionsAPI()
    if (res.code !== 0) {
      return
    }
    const riderId = Number(userStore.profile?.id || 0)
    if (!riderId) {
      return
    }
    const current = (res.data || []).find((item) => Number(item.riderId || 0) === riderId)
    if (current) {
      setOnlineStatus(Number(current.online || 0))
    }
  } catch (err) {
    console.error('同步骑手在线状态失败：', err)
  }
}

const handleOnlineNodeChange = (event: any) => {
  const idx = Number(event?.detail?.value ?? -1)
  if (!Number.isFinite(idx) || idx < 0 || idx >= onlineNodeOptions.value.length) {
    return
  }
  const target = onlineNodeOptions.value[idx]
  onlineNodeIndex.value = idx
  onlineNodeId.value = target.nodeId
}

const handleToggleOnline = async (event: any) => {
  await toggleOnline(event, onlineNodeId.value)
}

const loadRiderSpeed = async () => {
  try {
    const res = await getRiderSpeedAPI()
    if (res.code === 0 && res.data !== undefined && res.data !== null) {
      const numeric = Number(res.data)
      if (Number.isFinite(numeric) && numeric > 0) {
        setSpeedMps(numeric)
      }
    }
  } catch (err) {
    console.error('获取骑手速度失败：', err)
  } finally {
    speedDraft.value = speedMps.value.toFixed(2)
  }
}

const applySpeed = async () => {
  if (savingSpeed.value) {
    return
  }
  const numeric = Number(speedDraft.value)
  if (!Number.isFinite(numeric) || numeric < 0.5 || numeric > 12) {
    uni.showToast({ title: '请输入 0.50~12.00 的速度', icon: 'none' })
    return
  }
  savingSpeed.value = true
  try {
    await updateRiderSpeedAPI(numeric)
    setSpeedMps(numeric)
    speedDraft.value = speedMps.value.toFixed(2)
    uni.showToast({ title: '骑手速度已更新', icon: 'none' })
  } catch (err) {
    console.error('更新骑手速度失败：', err)
    uni.showToast({ title: '速度保存失败，请稍后重试', icon: 'none' })
  } finally {
    savingSpeed.value = false
  }
}

const displayGraph = computed<CampusGraphVO | undefined>(() => {
  const base = campusGraph.value
  if (!base) {
    return undefined
  }
  if (!replayMode.value || !replayPoints.value.length) {
    return base
  }

  const nodeId = Number(currentReplayPoint.value?.nodeId || 0)
  if (!nodeId) {
    return base
  }

  const riderId = Number(taskDetail.value?.riderId || userStore.profile?.id || 0)
  const riders = (base.riders || []).map((rider) => ({ ...rider }))
  let matched = false
  for (const rider of riders) {
    const rid = Number(rider.riderId || 0)
    if ((riderId > 0 && rid === riderId) || Number(rider.highlight || 0) === 1) {
      rider.currentNodeId = nodeId
      rider.highlight = 1
      matched = true
    }
  }

  if (!matched) {
    riders.push({
      riderId,
      riderName: riderName.value,
      riderPhone: riderPhone.value,
      currentNodeId: nodeId,
      activeLoad: 1,
      highlight: 1,
    })
  }

  return {
    ...base,
    dispatchStatus: 0,
    riders,
  }
})

const taskRouteText = computed(() => {
  const route = (taskDetail.value?.routeNodeIds || []).map((id) => Number(id)).filter((id) => Number.isFinite(id) && id > 0)
  if (!route.length) {
    return ''
  }
  const nodeNameMap = new Map<number, string>()
  ;(campusGraph.value?.nodes || []).forEach((node) => {
    const nodeId = Number(node.nodeId || 0)
    if (nodeId > 0) {
      nodeNameMap.set(nodeId, String(node.name || `节点${nodeId}`))
    }
  })
  return route.map((nodeId) => nodeNameMap.get(nodeId) || `节点${nodeId}`).join(' -> ')
})

const ensureRiderLogin = () => {
  if (!userStore.profile?.id || userStore.profile?.role !== 'RIDER') {
    uni.reLaunch({ url: '/pages/login/login' })
    return false
  }
  return true
}

const logout = () => {
  uni.showModal({
    title: '退出登录',
    content: '确认退出骑手账号吗？',
    success: async (res) => {
      if (!res.confirm) return
      try {
        if (online.value === 1) {
          await updateOnline(0)
        }
      } catch (err) {
        console.error('退出前切换离线失败：', err)
      }
      userStore.clearProfile()
      uni.removeStorageSync('login_redirect_url')
      uni.reLaunch({ url: '/pages/login/login' })
    },
  })
}

const handleOpenTask = async (task: RiderTask) => {
  await openTask(task, {
    beforeOpen: closeReplay,
  })
  syncProgressIndex()
}

const handleAction = async (action: string) => {
  await doAction(action, {
    afterAction: async () => {
      await loadIncomeAndBills()
    },
  })
  syncProgressIndex()
}

const callPhone = (phone?: string) => {
  quickCallPhone(phone)
}

const openNavigation = () => {
  const route = (campusGraph.value?.routeNodeIds || []).map((id) => Number(id))
  if (!route.length) {
    uni.showToast({ title: '暂无导航路线', icon: 'none' })
    return
  }

  const targetNodeId = route[route.length - 1]
  const targetNode = (campusGraph.value?.nodes || []).find((node) => Number(node.nodeId) === targetNodeId)
  if (!targetNode) {
    uni.showToast({ title: '无法定位导航点', icon: 'none' })
    return
  }

  openMapLocation({
    latitude: Number(targetNode.lat),
    longitude: Number(targetNode.lng),
    name: targetNode.name || '配送目的地',
    address: taskDetail.value?.deliveryAddress || '',
  })
}

onShow(async () => {
  if (!ensureRiderLogin()) {
    return
  }

  await Promise.all([
    loadTasks(),
    loadIncomeAndBills(),
    loadRiderSpeed(),
    loadBaseGraph(),
    syncRiderOnlineStatus(),
  ])

  await loadTaskDetail(selectedOrderId.value)
  syncProgressIndex()
  startHeartbeat(4000)
  startTaskAutoRefresh(10000)
})

onUnload(() => {
  stopReplay()
  stopHeartbeat()
  stopTaskAutoRefresh()
})
</script>

<style lang="less" scoped>
.page {
  padding-bottom: 20rpx;
}

.white_box {
  margin: 20rpx;
  background-color: var(--client-card-bg);
  border-radius: var(--client-card-radius);
  padding: 20rpx;
  box-shadow: var(--client-shadow);
}

.profile_head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 34rpx;
  font-weight: 700;
  color: var(--client-text-main);
}

.sub {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: var(--client-text-sub);
}

.online_wrap {
  display: flex;
  align-items: center;
}

.online_txt {
  font-size: 24rpx;
  color: var(--client-accent-deep);
  margin-right: 10rpx;
}

.actions {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 12rpx;
}

.online_node_wrap {
  margin-top: 16rpx;
  border-top: 1px solid #e7eef2;
  padding-top: 14rpx;
}

.online_node_label {
  font-size: 24rpx;
  color: var(--client-text-main);
  margin-bottom: 8rpx;
}

.online_node_picker {
  min-height: 62rpx;
  border: 1px solid #c9e5f5;
  border-radius: 10rpx;
  padding: 0 16rpx;
  font-size: 24rpx;
  line-height: 62rpx;
  color: var(--client-text-main);
  background: #f8fcff;
}

.online_node_tip {
  margin-top: 8rpx;
  font-size: 20rpx;
  color: #64748b;
}

.logout_btn {
  padding: 8rpx 20rpx;
  border-radius: 999rpx;
  border: 1px solid #ef4444;
  color: #ef4444;
  font-size: 22rpx;
  line-height: 1;
}

.speed_wrap {
  margin-top: 18rpx;
  border-top: 1px solid #e7eef2;
  padding-top: 16rpx;
}

.speed_label {
  font-size: 24rpx;
  color: var(--client-text-main);
  display: flex;
  flex-direction: column;
  gap: 4rpx;
}

.speed_hint {
  font-size: 20rpx;
  color: var(--client-text-sub);
}

.speed_actions {
  margin-top: 10rpx;
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.speed_input {
  flex: 1;
  height: 64rpx;
  border: 1px solid #c9e5f5;
  border-radius: 10rpx;
  padding: 0 16rpx;
  font-size: 24rpx;
  color: var(--client-text-main);
  background: #f8fcff;
}

.speed_btn {
  min-width: 148rpx;
  height: 64rpx;
  border-radius: 999rpx;
  background: #0ea5e9;
  color: #fff;
  font-size: 22rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.speed_btn.disabled {
  background: #7dd3fc;
}

.offline_graph_tip {
  font-size: 24rpx;
  color: var(--client-text-sub);
  line-height: 34rpx;
}
</style>

<style>
page {
  background-color: var(--client-bg-page);
}
</style>
