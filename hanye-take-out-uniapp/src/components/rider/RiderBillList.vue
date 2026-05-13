<template>
  <view class="panel">
    <view class="section_title">历史账单</view>
    <view v-if="bills.length === 0" class="empty">暂无历史账单</view>
    <view class="task_card" v-for="bill in bills" :key="`bill-${bill.orderId}`">
      <view class="line">订单号：{{ bill.orderNumber }}</view>
      <view class="line">完成时间：{{ formatDateTime(bill.deliveryTime) }}</view>
      <view class="line">订单金额：￥{{ formatMoney(bill.orderAmount) }}</view>
      <view class="line">本单收入：￥{{ formatMoney(bill.incomeAmount) }}</view>
      <view class="bill_actions">
        <view class="phone_btn replay_btn" @click="emit('replay', Number(bill.orderId || 0))">轨迹回放</view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import type { RiderBill } from '@/types/rider'

withDefaults(defineProps<{
  bills: RiderBill[]
}>(), {
  bills: () => [],
})

const emit = defineEmits<{
  (event: 'replay', orderId: number): void
}>()

const formatMoney = (money?: number) => Number(money || 0).toFixed(2)

const formatDateTime = (time?: string) => {
  if (!time) {
    return '-'
  }
  return String(time).replace('T', ' ')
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

  .task_card {
    border: 1rpx solid var(--client-border);
    border-radius: 14rpx;
    padding: 14rpx;
    margin-bottom: 12rpx;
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

  .bill_actions {
    margin-top: 10rpx;
    display: flex;
    justify-content: flex-end;
  }

  .phone_btn {
    text-align: center;
    background: #e0f2fe;
    color: #075985;
    padding: 12rpx 20rpx;
    border-radius: 12rpx;
    font-size: 24rpx;
  }

  .replay_btn {
    background: #dbeafe;
    color: #1e3a8a;
  }
}
</style>
