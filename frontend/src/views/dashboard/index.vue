<template>
  <div class="dashboard">
    <el-row :gutter="16" class="stat-row">
      <el-col :xs="12" :sm="8" :md="6" v-for="item in statCards" :key="item.label">
        <div class="stat-card page-card">
          <div class="stat-label">{{ item.label }}</div>
          <div class="stat-value">{{ item.value }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :md="12">
        <div class="page-card chart-card">
          <div class="card-title">资产状态分布</div>
          <div ref="statusChartRef" class="chart" />
        </div>
      </el-col>
      <el-col :xs="24" :md="12">
        <div class="page-card chart-card">
          <div class="card-title">资产价值趋势</div>
          <div ref="trendChartRef" class="chart" />
        </div>
      </el-col>
    </el-row>

    <div class="page-card">
      <div class="card-title">待办单据</div>
      <el-table :data="summary?.recentTodos || []" stripe empty-text="暂无待办">
        <el-table-column prop="type" label="类型" width="120" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="documentStatusTagType(row.status)" size="small">
              {{ documentStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts'
import { fetchDashboardSummary } from '@/api/ledger'
import type { DashboardSummary } from '@/types/ledger'
import { ASSET_STATUS_MAP } from '@/types/common'
import {
  documentStatusLabel,
  documentStatusTagType,
  formatDateTime,
  formatMoney,
} from '@/utils/format'

const summary = ref<DashboardSummary | null>(null)
const statusChartRef = ref<HTMLDivElement>()
const trendChartRef = ref<HTMLDivElement>()
let statusChart: echarts.ECharts | null = null
let trendChart: echarts.ECharts | null = null

const statCards = computed(() => {
  const s = summary.value
  return [
    { label: '资产总量', value: s?.totalAssets ?? '-' },
    { label: '原值合计', value: formatMoney(s?.totalOriginalValue) },
    { label: '净值合计', value: formatMoney(s?.totalNetValue) },
    { label: '闲置资产', value: s?.idleCount ?? '-' },
    { label: '维修中', value: s?.repairingCount ?? '-' },
    { label: '待审调拨', value: s?.pendingTransfers ?? '-' },
    { label: '待审报修', value: s?.pendingRepairs ?? '-' },
    { label: '进行中盘点', value: s?.pendingInventories ?? '-' },
  ]
})

function renderCharts(): void {
  if (!summary.value) return
  if (statusChartRef.value) {
    statusChart = echarts.init(statusChartRef.value)
    statusChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      color: ['#2563eb', '#64748b', '#f59e0b', '#ef4444', '#0ea5e9'],
      series: [
        {
          type: 'pie',
          radius: ['40%', '65%'],
          data: (summary.value.statusDistribution || []).map((d) => ({
            name: ASSET_STATUS_MAP[d.status] || d.status,
            value: d.count,
          })),
        },
      ],
    })
  }
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
    const trend = summary.value.valueTrend || []
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['原值', '净值'] },
      grid: { left: 48, right: 24, top: 40, bottom: 32 },
      xAxis: { type: 'category', data: trend.map((t) => t.period) },
      yAxis: { type: 'value' },
      color: ['#2563eb', '#10b981'],
      series: [
        { name: '原值', type: 'line', smooth: true, data: trend.map((t) => t.originalValue) },
        { name: '净值', type: 'line', smooth: true, data: trend.map((t) => t.netValue) },
      ],
    })
  }
}

function handleResize(): void {
  statusChart?.resize()
  trendChart?.resize()
}

onMounted(async () => {
  try {
    summary.value = await fetchDashboardSummary()
  } catch {
    summary.value = {
      totalAssets: 0,
      totalOriginalValue: 0,
      totalNetValue: 0,
      idleCount: 0,
      repairingCount: 0,
      pendingTransfers: 0,
      pendingRepairs: 0,
      pendingScraps: 0,
      pendingInventories: 0,
      statusDistribution: [],
      valueTrend: [],
      recentTodos: [],
    }
  }
  await nextTick()
  renderCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  statusChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped lang="scss">
.stat-row {
  margin-bottom: 0;
}

.stat-card {
  margin-bottom: 16px;

  .stat-label {
    color: $text-secondary;
    font-size: 13px;
  }

  .stat-value {
    margin-top: 8px;
    font-size: 22px;
    font-weight: 650;
    color: $text-primary;
  }
}

.chart-card {
  margin-bottom: 16px;
}

.card-title {
  font-weight: 600;
  margin-bottom: 12px;
}

.chart {
  height: 320px;
}
</style>
