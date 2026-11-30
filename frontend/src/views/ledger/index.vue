<template>
  <div>
    <div class="page-card">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="资产编号">
          <el-input v-model="query.assetCode" clearable />
        </el-form-item>
        <el-form-item label="资产名称">
          <el-input v-model="query.assetName" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable style="width: 140px">
            <el-option
              v-for="(label, value) in ASSET_STATUS_MAP"
              :key="value"
              :label="label"
              :value="value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="类别">
          <el-tree-select
            v-model="query.categoryId"
            :data="categories"
            :props="{ label: 'categoryName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item label="购置日期">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            start-placeholder="开始"
            end-placeholder="结束"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-row :gutter="16">
      <el-col :xs="24" :md="12">
        <div class="page-card">
          <div class="card-title">价值统计（按类别）</div>
          <div ref="valueChartRef" class="chart" />
        </div>
      </el-col>
      <el-col :xs="24" :md="12">
        <div class="page-card">
          <div class="card-title">使用分析（按部门）</div>
          <div ref="usageChartRef" class="chart" />
        </div>
      </el-col>
    </el-row>

    <div class="page-card">
      <div class="table-toolbar">
        <span class="card-title">台账明细</span>
        <el-button @click="loadCharts">刷新统计</el-button>
      </div>
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="assetCode" label="编号" min-width="130" />
        <el-table-column prop="assetName" label="名称" min-width="140" />
        <el-table-column prop="categoryName" label="类别" width="120" />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column prop="locationName" label="位置" min-width="120" />
        <el-table-column label="原值" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.purchasePrice) }}</template>
        </el-table-column>
        <el-table-column label="累计折旧" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.accumulatedDepreciation) }}</template>
        </el-table-column>
        <el-table-column label="净值" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.netValue) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="assetStatusTagType(row.status)" size="small">
              {{ assetStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.current"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { nextTick, onMounted, onUnmounted, reactive, ref, watch } from 'vue'
import * as echarts from 'echarts'
import { fetchLedgerAssets, fetchUsageAnalysis, fetchValueStats } from '@/api/ledger'
import { fetchCategories } from '@/api/asset'
import type { LedgerAsset, LedgerQuery, UsageAnalysis, ValueStats } from '@/types/ledger'
import type { AssetCategory } from '@/types/asset'
import { ASSET_STATUS_MAP } from '@/types/common'
import {
  assetStatusLabel,
  assetStatusTagType,
  formatMoney,
} from '@/utils/format'

const loading = ref(false)
const list = ref<LedgerAsset[]>([])
const total = ref(0)
const categories = ref<AssetCategory[]>([])
const dateRange = ref<[string, string] | null>(null)
const valueChartRef = ref<HTMLDivElement>()
const usageChartRef = ref<HTMLDivElement>()
let valueChart: echarts.ECharts | null = null
let usageChart: echarts.ECharts | null = null

const query = reactive<LedgerQuery>({
  current: 1,
  size: 10,
  assetCode: '',
  assetName: '',
  status: undefined,
  categoryId: undefined,
})

watch(dateRange, (val) => {
  query.purchaseDateStart = val?.[0]
  query.purchaseDateEnd = val?.[1]
})

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchLedgerAssets({ ...query })
    list.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

async function loadCharts(): Promise<void> {
  let stats: ValueStats | null = null
  let usage: UsageAnalysis | null = null
  try {
    stats = await fetchValueStats()
  } catch {
    stats = {
      totalOriginalValue: 0,
      totalNetValue: 0,
      totalAccumulated: 0,
      byCategory: [],
      byStatus: [],
      trend: [],
    }
  }
  try {
    usage = await fetchUsageAnalysis()
  } catch {
    usage = { deptUsage: [], locationUsage: [], idleRate: 0, repairingRate: 0 }
  }

  await nextTick()
  if (valueChartRef.value) {
    valueChart = valueChart || echarts.init(valueChartRef.value)
    valueChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['原值', '净值'] },
      grid: { left: 48, right: 16, top: 40, bottom: 40 },
      xAxis: {
        type: 'category',
        data: (stats.byCategory || []).map((i) => i.name),
        axisLabel: { rotate: 30 },
      },
      yAxis: { type: 'value' },
      color: ['#2563eb', '#10b981'],
      series: [
        {
          name: '原值',
          type: 'bar',
          data: (stats.byCategory || []).map((i) => i.originalValue),
        },
        {
          name: '净值',
          type: 'bar',
          data: (stats.byCategory || []).map((i) => i.netValue),
        },
      ],
    })
  }
  if (usageChartRef.value) {
    usageChart = usageChart || echarts.init(usageChartRef.value)
    usageChart.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: 0 },
      color: ['#2563eb', '#64748b', '#f59e0b', '#10b981', '#0ea5e9'],
      series: [
        {
          type: 'pie',
          radius: '60%',
          data: (usage.deptUsage || []).map((d) => ({
            name: d.deptName,
            value: d.count,
          })),
        },
      ],
    })
  }
}

function handleSearch(): void {
  query.current = 1
  loadData()
  loadCharts()
}

function handleReset(): void {
  query.assetCode = ''
  query.assetName = ''
  query.status = undefined
  query.categoryId = undefined
  dateRange.value = null
  handleSearch()
}

function handleResize(): void {
  valueChart?.resize()
  usageChart?.resize()
}

onMounted(async () => {
  categories.value = await fetchCategories().catch(() => [])
  await loadData()
  await loadCharts()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  valueChart?.dispose()
  usageChart?.dispose()
})
</script>

<style scoped lang="scss">
.card-title {
  font-weight: 600;
  margin-bottom: 8px;
}
.chart {
  height: 300px;
}
</style>
