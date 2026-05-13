<script setup lang="ts">
import CampusGraphPanel from '@/components/CampusGraphPanel.vue'
import type { CampusGraphVO, DispatchDetailVO, DispatchRiderCandidateVO } from '@/types/order'

const props = withDefaults(defineProps<{
  dispatchLoading: boolean
  reassignLoading: boolean
  dispatchDetail?: DispatchDetailVO
  selectedRiderId?: number
  canManualReassign: boolean
  campusGraph?: CampusGraphVO
}>(), {
  dispatchLoading: false,
  reassignLoading: false,
  dispatchDetail: undefined,
  selectedRiderId: undefined,
  canManualReassign: false,
  campusGraph: undefined,
})

const emit = defineEmits<{
  (event: 'update:selectedRiderId', value?: number): void
  (event: 'manual-reassign'): void
}>()

const getDispatchStatusText = (status?: number) => {
  if (status === -1 || status === undefined) {
    return '未派单'
  }
  if (status === 0) {
    return '已分配'
  }
  if (status === 1) {
    return '派送中'
  }
  if (status === 2) {
    return '已完成'
  }
  if (status === 3) {
    return '已取消'
  }
  return '-'
}

const formatSec = (sec?: number) => {
  if (sec === undefined || sec === null) {
    return '-'
  }
  const minutes = Math.floor(sec / 60)
  const seconds = sec % 60
  if (minutes <= 0) {
    return `${seconds}秒`
  }
  if (seconds === 0) {
    return `${minutes}分钟`
  }
  return `${minutes}分${seconds}秒`
}

const getCandidateLabel = (item: DispatchRiderCandidateVO) => {
  const onlineText = Number(item.online || 0) === 1 ? '在线' : '离线'
  if (onlineText === '在线') {
    const speedText = item.speedMps === undefined || item.speedMps === null ? '-' : Number(item.speedMps).toFixed(2)
    return `${item.riderName}（在线，位置${item.currentNodeName || '未知'}，速度${speedText}m/s，评分${item.score}，负载${item.activeLoad}）`
  }
  return `${item.riderName}（离线，负载${item.activeLoad}）`
}
</script>

<template>
  <div class="dispatch-panel" v-loading="dispatchLoading">
    <div class="dispatch-title">派单详情</div>
    <template v-if="dispatchDetail && dispatchDetail.dispatchStatus !== -1">
      <div class="dispatch-grid">
        <div><span class="label">派单状态：</span>{{ getDispatchStatusText(dispatchDetail.dispatchStatus) }}</div>
        <div><span class="label">当前骑手：</span>{{ dispatchDetail.riderName || '-' }} {{ dispatchDetail.riderPhone || '' }}</div>
        <div><span class="label">评分：</span>{{ dispatchDetail.assignScore ?? '-' }}</div>
        <div><span class="label">预计耗时：</span>{{ formatSec(dispatchDetail.etaSec) }}</div>
        <div class="route-line"><span class="label">路线：</span>{{ dispatchDetail.routeText || '-' }}</div>
      </div>
      <div class="dispatch-ops" v-if="canManualReassign">
        <el-select
          :model-value="selectedRiderId"
          @update:model-value="emit('update:selectedRiderId', $event as number)"
          placeholder="选择改派骑手"
          style="width: 280px"
        >
          <el-option
            v-for="item in dispatchDetail.riderCandidates || []"
            :key="item.riderId"
            :label="getCandidateLabel(item)"
            :value="item.riderId"
            :disabled="item.online !== 1"
          />
        </el-select>
        <el-button type="primary" :loading="reassignLoading" @click="emit('manual-reassign')">人工改派</el-button>
      </div>
    </template>
    <div v-else class="dispatch-empty">当前订单暂无派单记录</div>
    <div class="dispatch-graph">
      <campus-graph-panel :graph="campusGraph" :height="430" />
    </div>
  </div>
</template>

<style scoped lang="less">
.dispatch-panel {
  margin-top: 12px;
  border: 1px solid var(--client-border, #d8eef2);
  border-radius: 8px;
  background: var(--client-bg-soft, #f8fcfd);
  padding: 14px 18px;

  .dispatch-title {
    font-size: 14px;
    font-weight: 700;
    color: var(--client-text-main, #0f172a);
    margin-bottom: 10px;
  }

  .dispatch-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 8px 20px;
    color: var(--client-text-main, #0f172a);
    font-size: 13px;

    .label {
      color: var(--client-text-sub, #475569);
    }

    .route-line {
      width: 100%;
    }
  }

  .dispatch-ops {
    margin-top: 12px;
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .dispatch-empty {
    color: var(--client-text-sub, #64748b);
    font-size: 13px;
  }

  .dispatch-graph {
    margin-top: 12px;
  }
}
</style>
