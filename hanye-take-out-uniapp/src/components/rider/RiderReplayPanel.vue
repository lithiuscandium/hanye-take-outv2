<template>
  <view class="panel" v-if="points.length">
    <view class="section_title">订单轨迹回放</view>
    <view class="line">回放订单：{{ orderLabel }}</view>
    <view class="line">当前点：{{ currentPoint?.seq || 0 }}/{{ points.length }} {{ currentPoint?.nodeName || '-' }}</view>
    <view class="line">时间：{{ currentPoint?.reportTime || '-' }}</view>

    <slider
      class="replay_slider"
      :value="progress"
      :max="100"
      :min="0"
      :step="1"
      activeColor="#0ea5e9"
      backgroundColor="#e2e8f0"
      @change="emit('slider-change', $event)"
    />

    <view class="replay_actions" :class="{ two: !showClose }">
      <view class="phone_btn replay_btn" @click="emit('toggle')">{{ playing ? pauseText : playText }}</view>
      <view class="phone_btn replay_btn" @click="emit('reset')">重置</view>
      <view v-if="showClose" class="phone_btn replay_btn" @click="emit('close')">关闭</view>
    </view>
  </view>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  orderLabel: string
  points: Array<{
    seq?: number
    nodeName?: string
    reportTime?: string
  }>
  currentPoint?: {
    seq?: number
    nodeName?: string
    reportTime?: string
  }
  progress: number
  playing: boolean
  showClose?: boolean
  playText?: string
  pauseText?: string
}>(), {
  orderLabel: '-',
  points: () => [],
  currentPoint: undefined,
  progress: 0,
  playing: false,
  showClose: true,
  playText: '播放',
  pauseText: '暂停',
})

const emit = defineEmits<{
  (event: 'toggle'): void
  (event: 'reset'): void
  (event: 'close'): void
  (event: 'slider-change', eventData: any): void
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

  .replay_slider {
    margin-top: 10rpx;
  }

  .replay_actions {
    margin-top: 10rpx;
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 10rpx;
  }

  .replay_actions.two {
    grid-template-columns: repeat(2, 1fr);
  }

  .phone_btn {
    text-align: center;
    background: #e0f2fe;
    color: #075985;
    padding: 16rpx 0;
    border-radius: 12rpx;
    font-size: 24rpx;
  }

  .replay_btn {
    background: #dbeafe;
    color: #1e3a8a;
  }
}
</style>
