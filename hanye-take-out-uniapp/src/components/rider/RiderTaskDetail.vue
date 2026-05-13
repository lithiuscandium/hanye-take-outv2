<template>
  <view class="panel" v-if="detail">
    <view class="section_title">任务详情</view>
    <view class="line">商家：{{ detail.shopName }}（{{ detail.shopAddress }}）</view>
    <view class="line">用户：{{ detail.consignee }}（{{ detail.userPhone }}）</view>
    <view class="line">备注：{{ detail.remark || '无' }}</view>
    <view class="line">路线节点：{{ routeText || detail.routeNodeIds?.join(' -> ') || '-' }}</view>

    <view class="phone_row">
      <view class="phone_btn" @click="emit('call-shop', detail.shopPhone)">联系商家</view>
      <view class="phone_btn" @click="emit('call-user', detail.userPhone)">联系用户</view>
      <view class="phone_btn nav" @click="emit('navigate')">导航入口</view>
    </view>

    <view class="action_row">
      <view class="action_btn" @click="emit('action', 'ARRIVED_SHOP')">到店</view>
      <view class="action_btn" @click="emit('action', 'PICKED_UP')">已取餐</view>
      <view class="action_btn" @click="emit('action', 'DELIVERING')">配送中</view>
      <view class="action_btn warn" @click="emit('action', 'DELIVERED')">已送达</view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type { RiderTask } from '@/types/rider'

const props = withDefaults(defineProps<{
  detail?: RiderTask
  routeText?: string
}>(), {
  detail: undefined,
  routeText: '',
})

const routeText = computed(() => String(props.routeText || '').trim())

const emit = defineEmits<{
  (event: 'call-shop', phone?: string): void
  (event: 'call-user', phone?: string): void
  (event: 'navigate'): void
  (event: 'action', action: string): void
}>()
</script>

<style scoped lang="less">
.panel {
  .section_title {
    font-size: 30rpx;
    font-weight: 600;
    margin-bottom: 14rpx;
    color: var(--client-text-main);
  }

  .line {
    font-size: 24rpx;
    color: var(--client-text-sub);
    line-height: 36rpx;
  }

  .phone_row {
    display: flex;
    gap: 12rpx;
    margin-top: 14rpx;
  }

  .phone_btn {
    flex: 1;
    text-align: center;
    background: #e0f2fe;
    color: #075985;
    padding: 16rpx 0;
    border-radius: 12rpx;
    font-size: 24rpx;
  }

  .phone_btn.nav {
    background: #dbeafe;
    color: #1d4ed8;
  }

  .action_row {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 10rpx;
    margin-top: 12rpx;
  }

  .action_btn {
    text-align: center;
    background: #22c55e;
    color: #fff;
    border-radius: 10rpx;
    padding: 14rpx 0;
    font-size: 22rpx;
  }

  .action_btn.warn {
    background: #f97316;
  }
}
</style>
