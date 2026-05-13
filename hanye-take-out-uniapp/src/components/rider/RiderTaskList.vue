<template>
  <view class="panel">
    <view class="section_title">{{ title }}</view>
    <view class="task_summary" v-if="mode === 'mine'">
      <view class="pill">当前单：{{ currentOrderNumber || '无' }}</view>
      <view class="pill">下一单：{{ nextOrderNumber || '无' }}</view>
    </view>

    <view v-if="tasks.length === 0" class="empty">{{ emptyText }}</view>

    <view
      class="task_card"
      v-for="task in tasks"
      :key="`${mode}-${task.orderId}`"
      :class="{ active: selectedOrderId === Number(task.orderId) }"
      @click="emit('select', task)"
    >
      <view class="line">订单号：{{ task.orderNumber }}</view>
      <view v-if="mode === 'pending'" class="line">收货人：{{ task.consignee }} {{ task.userPhone }}</view>
      <view v-if="mode === 'pending'" class="line">地址：{{ task.deliveryAddress }}</view>
      <view v-if="mode === 'mine'" class="line">状态：{{ dispatchStatusText(task.dispatchStatus) }}</view>
      <view v-if="mode === 'mine'" class="line">配送顺序：#{{ (task.progressIndex || 0) + 1 }}/{{ task.totalPoints || 0 }}</view>
    </view>
  </view>
</template>

<script setup lang="ts">
import type { RiderTask } from '@/types/rider'

const props = withDefaults(defineProps<{
  title: string
  mode: 'pending' | 'mine'
  tasks: RiderTask[]
  selectedOrderId?: number
  currentOrderNumber?: string
  nextOrderNumber?: string
  emptyText?: string
}>(), {
  emptyText: '暂无任务',
  selectedOrderId: undefined,
  currentOrderNumber: '',
  nextOrderNumber: '',
})

const emit = defineEmits<{
  (event: 'select', task: RiderTask): void
}>()

const dispatchStatusText = (status?: number) => {
  if (status === 0) return '已分配'
  if (status === 1) return '配送中'
  if (status === 2) return '已完成'
  if (status === 3) return '已取消'
  return '未知'
}
</script>

<style scoped lang="less">
.panel {
  .section_title {
    font-size: 30rpx;
    font-weight: 600;
    margin-bottom: 14rpx;
    color: var(--client-text-main);
  }

  .task_summary {
    display: flex;
    gap: 12rpx;
    margin-bottom: 12rpx;

    .pill {
      padding: 8rpx 16rpx;
      border-radius: 999rpx;
      background: #eef6ff;
      color: var(--client-accent-deep);
      font-size: 22rpx;
    }
  }

  .task_card {
    border: 1rpx solid var(--client-border);
    border-radius: 14rpx;
    padding: 14rpx;
    margin-bottom: 12rpx;
  }

  .task_card.active {
    border-color: var(--client-accent);
    background-color: #f0f9ff;
  }

  .line {
    font-size: 24rpx;
    color: var(--client-text-sub);
    line-height: 36rpx;
  }

  .empty {
    font-size: 24rpx;
    color: #94a3b8;
  }
}
</style>
