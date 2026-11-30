<template>
  <div class="dashboard">
    <el-row :gutter="16" class="stat-row">
      <el-col
        v-for="item in statCards"
        :key="item.label"
        :xs="12"
        :sm="8"
        :md="6"
        :lg="3"
      >
        <div class="stat-card" :style="{ '--accent': item.color }">
          <div class="stat-icon" :style="{ background: item.bg }">
            <el-icon :size="22"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-body">
            <div class="stat-label">{{ item.label }}</div>
            <div class="stat-value">{{ item.value }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :xs="24" :md="10">
        <div class="page-card chart-card">
          <div class="card-head">
            <div class="card-title">资产状态分布</div>
            <span class="card-sub">按生命周期状态统计</span>
          </div>
          <div ref="statusChartRef" class="chart" />
        </div>
      </el-col>
      <el-col :xs="24" :md="14">
        <div class="page-card chart-card">
          <div class="card-head">
            <div class="card-title">资产价值趋势</div>
            <span class="card-sub">近 6 个月原值 / 净值</span>
          </div>
          <div ref="trendChartRef" class="chart" />
        </div>
      </el-col>
    </el-row>

    <div class="page-card">
      <div class="card-head">
        <div class="card-title">待办单据</div>
        <span class="card-sub">调拨 · 报修 · 报废 · 盘点</span>
      </div>
      <el-table :data="summary?.recentTodos || []" stripe empty-text="暂无待办">
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <div class="todo-type">
              <el-icon :size="16" :color="todoTypeMeta(row.type).color">
                <component :is="todoTypeMeta(row.type).icon" />
              </el-icon>
              <span>{{ row.type }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="240" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="documentStatusTagType(row.status)" size="small" effect="light" round>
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
import {
  Box,
  Coin,
  Wallet,
  House,
  Tools,
  Sort,
  Warning,
  List,
  Document,
  Delete,
} from '@element-plus/icons-vue'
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

const STATUS_COLORS: Record<string, string> = {
  in_use: '#2563eb',
  idle: '#94a3b8',
  repairing: '#f59e0b',
  scrapped: '#ef4444',
  transferring: '#06b6d4',
}

const statCards = computed(() => {
  const s = summary.value
  return [
    {
      label: '资产总量',
      value: s?.totalAssets ?? '-',
      icon: Box,
      color: '#2563eb',
      bg: 'linear-gradient(135deg, #dbeafe, #eff6ff)',
    },
    {
      label: '原值合计',
      value: formatMoney(s?.totalOriginalValue),
      icon: Coin,
      color: '#7c3aed',
      bg: 'linear-gradient(135deg, #ede9fe, #f5f3ff)',
    },
    {
      label: '净值合计',
      value: formatMoney(s?.totalNetValue),
      icon: Wallet,
      color: '#059669',
      bg: 'linear-gradient(135deg, #d1fae5, #ecfdf5)',
    },
    {
      label: '闲置资产',
      value: s?.idleCount ?? '-',
      icon: House,
      color: '#64748b',
      bg: 'linear-gradient(135deg, #e2e8f0, #f8fafc)',
    },
    {
      label: '维修中',
      value: s?.repairingCount ?? '-',
      icon: Tools,
      color: '#d97706',
      bg: 'linear-gradient(135deg, #fef3c7, #fffbeb)',
    },
    {
      label: '待审调拨',
      value: s?.pendingTransfers ?? '-',
      icon: Sort,
      color: '#0891b2',
      bg: 'linear-gradient(135deg, #cffafe, #ecfeff)',
    },
    {
      label: '待审报修',
      value: s?.pendingRepairs ?? '-',
      icon: Warning,
      color: '#e11d48',
      bg: 'linear-gradient(135deg, #ffe4e6, #fff1f2)',
    },
    {
      label: '进行中盘点',
      value: s?.pendingInventories ?? '-',
      icon: List,
      color: '#4f46e5',
      bg: 'linear-gradient(135deg, #e0e7ff, #eef2ff)',
    },
  ]
})

function todoTypeMeta(type: string): { icon: typeof Document; color: string } {
  const map: Record<string, { icon: typeof Document; color: string }> = {
    调拨: { icon: Sort, color: '#0891b2' },
    报修: { icon: Tools, color: '#d97706' },
    报废: { icon: Delete, color: '#ef4444' },
    盘点: { icon: List, color: '#4f46e5' },
  }
  return map[type] || { icon: Document, color: '#64748b' }
}

function renderCharts(): void {
  if (!summary.value) return

  if (statusChartRef.value) {
    statusChart?.dispose()
    statusChart = echarts.init(statusChartRef.value)
    const pieData = (summary.value.statusDistribution || []).map((d) => ({
      name: ASSET_STATUS_MAP[d.status] || d.status,
      value: d.count,
      itemStyle: { color: STATUS_COLORS[d.status] || '#64748b' },
    }))
    statusChart.setOption({
      tooltip: {
        trigger: 'item',
        formatter: '{b}<br/>数量：{c}（{d}%）',
      },
      legend: {
        bottom: 8,
        icon: 'circle',
        itemWidth: 10,
        itemHeight: 10,
        textStyle: { color: '#64748b', fontSize: 12 },
      },
      series: [
        {
          type: 'pie',
          radius: ['48%', '72%'],
          center: ['50%', '46%'],
          avoidLabelOverlap: true,
          itemStyle: {
            borderRadius: 8,
            borderColor: '#fff',
            borderWidth: 3,
          },
          label: {
            show: true,
            formatter: '{b}\n{c}',
            color: '#334155',
            fontSize: 12,
            lineHeight: 16,
          },
          labelLine: {
            length: 12,
            length2: 8,
          },
          emphasis: {
            scale: true,
            scaleSize: 6,
            itemStyle: { shadowBlur: 12, shadowColor: 'rgba(15,23,42,0.18)' },
          },
          data: pieData.length
            ? pieData
            : [{ name: '暂无数据', value: 1, itemStyle: { color: '#e2e8f0' } }],
        },
      ],
    })
  }

  if (trendChartRef.value) {
    trendChart?.dispose()
    trendChart = echarts.init(trendChartRef.value)
    const trend = summary.value.valueTrend || []
    trendChart.setOption({
      tooltip: {
        trigger: 'axis',
        backgroundColor: 'rgba(15,23,42,0.9)',
        borderWidth: 0,
        textStyle: { color: '#fff' },
        valueFormatter: (v: number | string) =>
          typeof v === 'number' ? `¥ ${v.toLocaleString()}` : String(v),
      },
      legend: {
        top: 0,
        right: 8,
        icon: 'roundRect',
        itemWidth: 14,
        itemHeight: 8,
        textStyle: { color: '#64748b' },
      },
      grid: { left: 56, right: 20, top: 40, bottom: 28 },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: trend.map((t) => t.period),
        axisLine: { lineStyle: { color: '#e2e8f0' } },
        axisLabel: { color: '#64748b' },
        axisTick: { show: false },
      },
      yAxis: {
        type: 'value',
        splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } },
        axisLabel: {
          color: '#94a3b8',
          formatter: (v: number) => (v >= 10000 ? `${(v / 10000).toFixed(1)}万` : String(v)),
        },
      },
      series: [
        {
          name: '原值',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          lineStyle: { width: 3 },
          itemStyle: { color: '#2563eb' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(37,99,235,0.28)' },
              { offset: 1, color: 'rgba(37,99,235,0.02)' },
            ]),
          },
          data: trend.map((t) => t.originalValue),
        },
        {
          name: '净值',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          lineStyle: { width: 3 },
          itemStyle: { color: '#10b981' },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(16,185,129,0.22)' },
              { offset: 1, color: 'rgba(16,185,129,0.02)' },
            ]),
          },
          data: trend.map((t) => t.netValue),
        },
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
  margin-bottom: 4px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
  padding: 16px;
  background: #fff;
  border: 1px solid $border-color;
  border-radius: 12px;
  box-shadow: 0 1px 2px rgba(15, 23, 42, 0.04);
  transition: transform 0.18s ease, box-shadow 0.18s ease;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    left: 0;
    top: 0;
    bottom: 0;
    width: 3px;
    background: var(--accent, $primary);
  }

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 8px 20px rgba(15, 23, 42, 0.08);
  }
}

.stat-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--accent, $primary);
  flex-shrink: 0;
}

.stat-body {
  min-width: 0;
}

.stat-label {
  color: $text-secondary;
  font-size: 12px;
  line-height: 1.2;
}

.stat-value {
  margin-top: 6px;
  font-size: 20px;
  font-weight: 700;
  color: $text-primary;
  letter-spacing: -0.02em;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.chart-card {
  margin-bottom: 16px;
}

.card-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 8px;
}

.card-title {
  font-weight: 650;
  font-size: 15px;
  color: $text-primary;
}

.card-sub {
  color: $text-secondary;
  font-size: 12px;
}

.chart {
  height: 320px;
}

.todo-type {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
</style>
