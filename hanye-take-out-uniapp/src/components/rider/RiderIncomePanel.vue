<template>
  <view class="panel">
    <view class="section_title">收益与账单</view>
    <view class="income_grid">
      <view class="income_card">
        <view class="income_label">今日单量</view>
        <view class="income_value">{{ summary.todayOrderCount || 0 }}</view>
      </view>
      <view class="income_card">
        <view class="income_label">今日收入</view>
        <view class="income_value">￥{{ formatMoney(summary.todayIncome) }}</view>
      </view>
      <view class="income_card">
        <view class="income_label">累计单量</view>
        <view class="income_value">{{ summary.totalOrderCount || 0 }}</view>
      </view>
      <view class="income_card">
        <view class="income_label">累计收入</view>
        <view class="income_value">￥{{ formatMoney(summary.totalIncome) }}</view>
      </view>
    </view>
    <view class="income_hint">
      历史统计：累计营业额 ￥{{ formatMoney(summary.totalOrderAmount) }}（按模拟收入比例计算）
    </view>
  </view>
</template>

<script setup lang="ts">
import type { RiderIncomeSummary } from '@/types/rider'

const props = withDefaults(defineProps<{
  summary: RiderIncomeSummary
}>(), {
  summary: () => ({}),
})

const formatMoney = (money?: number) => Number(money || 0).toFixed(2)
</script>

<style scoped lang="less">
.panel {
  .section_title {
    font-size: 30rpx;
    font-weight: 600;
    margin-bottom: 14rpx;
    color: var(--client-text-main);
  }

  .income_grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12rpx;
  }

  .income_card {
    padding: 16rpx;
    border-radius: 14rpx;
    background: var(--client-card-soft);
    border: 1rpx solid var(--client-border);
  }

  .income_label {
    font-size: 22rpx;
    color: var(--client-text-sub);
  }

  .income_value {
    margin-top: 8rpx;
    font-size: 30rpx;
    font-weight: 700;
    color: var(--client-text-main);
  }

  .income_hint {
    margin-top: 14rpx;
    font-size: 22rpx;
    color: var(--client-text-sub);
  }
}
</style>
