<template>
  <div>
    <div class="page-card">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="会计期间">
          <el-date-picker
            v-model="query.period"
            type="month"
            value-format="YYYY-MM"
            clearable
          />
        </el-form-item>
        <el-form-item label="资产编号">
          <el-input v-model="query.assetCode" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="page-card">
      <div class="table-toolbar">
        <el-button type="primary" @click="runVisible = true">批量计提</el-button>
        <el-button :disabled="!selectedAssetId" @click="loadAssetDetail">单资产明细</el-button>
      </div>
      <el-table
        v-loading="loading"
        :data="list"
        border
        stripe
        highlight-current-row
        @current-change="(row: DepreciationRecord | null) => (selectedAssetId = row?.assetId)"
      >
        <el-table-column prop="period" label="期间" width="100" />
        <el-table-column prop="assetCode" label="资产编号" min-width="130" />
        <el-table-column prop="assetName" label="资产名称" min-width="140" />
        <el-table-column label="原值" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.originalValue) }}</template>
        </el-table-column>
        <el-table-column label="本期折旧" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.depreciationAmount) }}</template>
        </el-table-column>
        <el-table-column label="累计折旧" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.accumulated) }}</template>
        </el-table-column>
        <el-table-column label="净值" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.netValue) }}</template>
        </el-table-column>
        <el-table-column prop="method" label="方法" width="120" />
        <el-table-column prop="status" label="状态" width="90" />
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

    <el-dialog v-model="detailVisible" title="单资产折旧明细" width="760px">
      <el-table :data="assetDetails" border>
        <el-table-column prop="period" label="期间" width="100" />
        <el-table-column label="本期折旧" align="right">
          <template #default="{ row }">{{ formatMoney(row.depreciationAmount) }}</template>
        </el-table-column>
        <el-table-column label="累计折旧" align="right">
          <template #default="{ row }">{{ formatMoney(row.accumulated) }}</template>
        </el-table-column>
        <el-table-column label="净值" align="right">
          <template #default="{ row }">{{ formatMoney(row.netValue) }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <RunDialog v-model:visible="runVisible" @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchAssetDepreciations, fetchDepreciations } from '@/api/depreciation'
import RunDialog from '@/components/depreciation/RunDialog.vue'
import type { DepreciationQuery, DepreciationRecord } from '@/types/depreciation'
import { formatMoney } from '@/utils/format'

const loading = ref(false)
const list = ref<DepreciationRecord[]>([])
const total = ref(0)
const runVisible = ref(false)
const detailVisible = ref(false)
const selectedAssetId = ref<number>()
const assetDetails = ref<DepreciationRecord[]>([])
const query = reactive<DepreciationQuery>({
  current: 1,
  size: 10,
  period: '',
  assetCode: '',
})

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchDepreciations({ ...query })
    list.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

async function loadAssetDetail(): Promise<void> {
  if (!selectedAssetId.value) return
  assetDetails.value = await fetchAssetDepreciations(selectedAssetId.value)
  detailVisible.value = true
  ElMessage.success('已加载明细')
}

function handleSearch(): void {
  query.current = 1
  loadData()
}

function handleReset(): void {
  query.period = ''
  query.assetCode = ''
  handleSearch()
}

onMounted(loadData)
</script>
