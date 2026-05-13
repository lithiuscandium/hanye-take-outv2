<template>
  <view class="page">
    <view class="white_box">
      <view class="order_status">{{ statusName }}</view>
      <view class="time_box" v-if="order.status === 1">
        <view class="time" v-if="countdownReady && countdownStore.showM <= 0 && countdownStore.showS <= 0">订单已超时</view>
        <view class="time" v-else>
          支付剩余时间
          <uni-countdown
            color="#64748b"
            :show-day="false"
            :show-hour="false"
            :minute="countdownStore.showM"
            :second="countdownStore.showS"
          ></uni-countdown>
        </view>
      </view>
      <view class="btn_box">
        <view class="btn ghost" v-if="(order.status as number) <= 2" @click="cancelOrder">取消订单</view>
        <view
          class="btn primary"
          v-if="order.status === 1 && (countdownStore.showM > 0 || countdownStore.showS > 0)"
          @click="toPay"
        >
          立即支付
        </view>
        <view class="btn primary" v-if="order.status === 2" @click="pushOrder">催单</view>
        <view class="btn ghost" v-if="order.status === 2 || order.status === 6" @click="reOrder">再来一单</view>
      </view>
    </view>

    <view class="white_box">
      <campus-graph-canvas title="配送路网与轨迹" :graph="displayGraph" :height-rpx="480" />
      <view class="track_info" v-if="track.riderName">
        骑手：{{ track.riderName }} {{ track.riderPhone }} ｜预计送达：{{ formatEta(track.etaSec) }}
      </view>
      <rider-replay-panel
        v-if="track.replayPoints && track.replayPoints.length"
        :order-label="String(order.number || '-')"
        :points="(track.replayPoints || []) as any"
        :current-point="currentReplayPoint as any"
        :progress="replayProgress"
        :playing="replayPlaying"
        :show-close="false"
        play-text="开始回放"
        pause-text="暂停回放"
        @toggle="toggleReplay"
        @reset="resetReplay"
        @slider-change="onReplaySliderChange"
      />
    </view>

    <view class="white_box">
      <view class="section_title">订单菜品</view>
      <view class="order_list">
        <view class="order_item" v-for="(obj, index) in order.orderDetailList" :key="index">
          <image mode="aspectFill" :src="obj.pic" class="dish_img"></image>
          <view class="dish_info">
            <view class="dish_name">{{ obj.name }}</view>
            <view v-if="obj.dishFlavor" class="dish_flavor">{{ obj.dishFlavor }}</view>
            <view class="dish_number" v-if="obj.number && obj.number > 0">x {{ obj.number }}</view>
          </view>
          <view class="dish_price">￥{{ obj.amount }}</view>
        </view>
      </view>
      <view class="line_row"><text>打包费</text><text>￥{{ order.packAmount }}</text></view>
      <view class="line_row"><text>配送费</text><text>￥6</text></view>
      <view class="total_row">总价 ￥{{ order.amount }}</view>
    </view>

    <view class="white_box">
      <view class="contact" @click="connectShop">联系商家</view>
    </view>

    <view class="white_box">
      <view class="line_row"><text>备注</text><text>{{ order.remark || '-' }}</text></view>
      <view class="line_row"><text>餐具份数</text><text>{{ tablewareText }}</text></view>
      <view class="line_row"><text>发票</text><text>本店不支持线上发票，请致电商家提供</text></view>
    </view>

    <view class="white_box">
      <view class="line_row"><text>订单号</text><text>{{ order.number }}</text></view>
      <view class="line_row"><text>下单时间</text><text>{{ order.orderTime }}</text></view>
      <view class="line_row"><text>地址</text><text class="line_address">{{ order.address }}</text></view>
      <view class="line_row"><text>餐具数量</text><text>{{ tablewareText }}</text></view>
    </view>

    <pushMsg ref="childComp"></pushMsg>
  </view>
</template>

<script lang="ts" setup>
import pushMsg from '../../components/message/pushMsg.vue'
import CampusGraphCanvas from '@/components/campus/CampusGraphCanvas.vue'
import RiderReplayPanel from '@/components/rider/RiderReplayPanel.vue'
import { computed, ref, watch } from 'vue'
import { onLoad, onUnload } from '@dcloudio/uni-app'
import type { CampusGraphVO } from '@/types/order'
import { useCountdownStore } from '@/stores/modules/countdown'
import { useOrderDetailData } from '@/composables/order/useOrderDetailData'
import { useOrderReplay } from '@/composables/order/useOrderReplay'
import { quickCallPhone } from '@/utils/client'

const childComp = ref<any>(null)

const statusList = [
  { status: 0, name: '全部订单' },
  { status: 1, name: '等待支付' },
  { status: 2, name: '等待商家接单' },
  { status: 3, name: '商家已接单' },
  { status: 4, name: '正在派送中' },
  { status: 5, name: '订单已完成' },
  { status: 6, name: '订单已取消' },
]

const countdownStore = useCountdownStore()
const countdownReady = ref(false)
const PAY_TIMEOUT_MS = 15 * 60 * 1000
let orderCountdownTimer: ReturnType<typeof setInterval> | undefined

const {
  order,
  track,
  campusGraph,
  initOrderDetail,
  disposeOrderDetail,
  cancelOrder: cancelOrderFlow,
  urgeOrder,
  reOrder: reOrderFlow,
  payOrder,
  formatEta,
} = useOrderDetailData()

const replayPoints = computed(() => (track.replayPoints || []) as Array<{
  seq?: number
  nodeId?: number
  nodeName?: string
  reportTime?: string
}>)

const {
  replayMode,
  replayPlaying,
  currentReplayPoint,
  replayProgress,
  stopReplay,
  syncReplayByPoints,
  toggleReplay,
  resetReplay,
  onReplaySliderChange,
} = useOrderReplay(replayPoints)

watch(
  replayPoints,
  () => {
    syncReplayByPoints()
  },
  { deep: true, immediate: true }
)

const statusName = computed(() => {
  const status = Number(order.status || 0)
  return statusList[status]?.name || '订单详情'
})

const tablewareText = computed(() => {
  if (order.tablewareNumber === -1) {
    return '无需餐具'
  }
  if (order.tablewareNumber === 0) {
    return '商家根据餐量提供'
  }
  return order.tablewareNumber
})

const displayGraph = computed<CampusGraphVO | undefined>(() => {
  const base = campusGraph.value
  const points = replayPoints.value

  if (!base || !replayMode.value || !points.length) {
    return base
  }

  const nodeId = Number(currentReplayPoint.value?.nodeId || 0)
  if (!nodeId) {
    return base
  }

  const riderId = Number(base.riderId || 0)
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

  if (!matched && riderId > 0) {
    riders.push({
      riderId,
      riderName: track.riderName,
      riderPhone: track.riderPhone,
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

onLoad(async (options) => {
  const id = Number(options?.orderId || 0)
  if (!id) {
    return
  }
  countdownReady.value = false
  await initOrderDetail(id)
  startOrderCountdown()
  syncReplayByPoints()
})

onUnload(() => {
  stopOrderCountdown()
  stopReplay()
  disposeOrderDetail()
})

const cancelOrder = async () => {
  await cancelOrderFlow()
  refreshOrderCountdown()
  syncReplayByPoints()
}

const pushOrder = async () => {
  await urgeOrder(() => {
    if (childComp.value) {
      childComp.value.openPopup()
    }
  })
  syncReplayByPoints()
}

const reOrder = async () => {
  await reOrderFlow()
}

const connectShop = () => {
  const shopPhone = (order as any).shopPhone as string | undefined
  quickCallPhone(shopPhone, '商家电话暂未开放')
}

const toPay = async () => {
  if (countdownReady.value && countdownStore.showM <= 0 && countdownStore.showS <= 0) {
    uni.showToast({
      title: '订单已超时，请重新下单',
      icon: 'none',
    })
    return
  }
  await payOrder(countdownStore)
}

const stopOrderCountdown = () => {
  if (orderCountdownTimer) {
    clearInterval(orderCountdownTimer)
    orderCountdownTimer = undefined
  }
}

const parseOrderTimeMs = (value: unknown) => {
  if (!value) {
    return 0
  }
  const normalized = String(value).replace(' ', 'T')
  const parsed = new Date(normalized).getTime()
  return Number.isNaN(parsed) ? 0 : parsed
}

const refreshOrderCountdown = () => {
  if (Number(order.status) !== 1) {
    countdownStore.showM = 0
    countdownStore.showS = 0
    countdownReady.value = true
    stopOrderCountdown()
    return
  }
  const orderTimeMs = parseOrderTimeMs(order.orderTime)
  if (!orderTimeMs) {
    countdownStore.showM = 0
    countdownStore.showS = 0
    countdownReady.value = true
    stopOrderCountdown()
    return
  }
  const remainMs = orderTimeMs + PAY_TIMEOUT_MS - Date.now()
  if (remainMs <= 0) {
    countdownStore.showM = 0
    countdownStore.showS = 0
    countdownReady.value = true
    stopOrderCountdown()
    return
  }
  const totalSec = Math.floor(remainMs / 1000)
  countdownStore.showM = Math.floor(totalSec / 60)
  countdownStore.showS = totalSec % 60
  countdownReady.value = true
}

const startOrderCountdown = () => {
  stopOrderCountdown()
  refreshOrderCountdown()
  if (Number(order.status) === 1 && (countdownStore.showM > 0 || countdownStore.showS > 0)) {
    orderCountdownTimer = setInterval(() => {
      refreshOrderCountdown()
    }, 1000)
  }
}
</script>

<style lang="less" scoped>
.page {
  padding-bottom: 16rpx;
}

.white_box {
  margin: 20rpx;
  background-color: var(--client-card-bg);
  border-radius: var(--client-card-radius);
  padding: 20rpx;
  box-shadow: var(--client-shadow);
}

.order_status {
  padding: 12rpx 0;
  font-size: 36rpx;
  color: var(--client-text-main);
  font-weight: 700;
  text-align: center;
}

.time_box {
  padding: 12rpx 0;
  font-size: 24rpx;
  color: var(--client-text-sub);
  text-align: center;

  .time {
    display: flex;
    justify-content: center;
    gap: 6rpx;
  }
}

.btn_box {
  display: flex;
  justify-content: center;
  gap: 14rpx;
  margin-top: 10rpx;

  .btn {
    min-width: 180rpx;
    padding: 14rpx 0;
    border-radius: 10rpx;
    font-size: 28rpx;
    text-align: center;
  }

  .btn.ghost {
    border: 1px solid #cbd5e1;
    color: var(--client-text-main);
    background: #fff;
  }

  .btn.primary {
    border: 1px solid var(--client-accent);
    background: var(--client-accent);
    color: #fff;
  }
}

.track_info {
  padding: 16rpx 6rpx 8rpx;
  font-size: 24rpx;
  color: var(--client-text-sub);
}

.section_title {
  font-size: 30rpx;
  font-weight: 600;
  color: var(--client-text-main);
  margin-bottom: 16rpx;
}

.order_list {
  .order_item {
    display: flex;
    align-items: center;
    gap: 18rpx;
    margin-bottom: 16rpx;
  }

  .dish_img {
    width: 100rpx;
    height: 100rpx;
    border-radius: 10rpx;
    background: #f1f5f9;
  }

  .dish_info {
    flex: 1;
  }

  .dish_name {
    font-size: 28rpx;
    color: var(--client-text-main);
    font-weight: 600;
  }

  .dish_flavor,
  .dish_number {
    margin-top: 8rpx;
    font-size: 22rpx;
    color: var(--client-text-sub);
  }

  .dish_price {
    font-size: 28rpx;
    color: #ef4444;
    font-weight: 600;
  }
}

.line_row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16rpx;
  padding: 12rpx 0;
  border-top: 1px solid #f1f5f9;
  font-size: 26rpx;
  color: var(--client-text-sub);
}

.line_address {
  text-align: right;
}

.total_row {
  margin-top: 10rpx;
  text-align: right;
  font-size: 30rpx;
  font-weight: 700;
  color: var(--client-text-main);
}

.contact {
  text-align: center;
  font-size: 30rpx;
  color: var(--client-accent-deep);
  font-weight: 600;
  padding: 10rpx 0;
}
</style>

<style>
page {
  background-color: var(--client-bg-page);
}
</style>
