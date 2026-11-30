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
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-row :gutter="16">
      <el-col :span="14">
        <div class="page-card">
          <div class="table-toolbar">
            <span class="title">资产列表</span>
            <el-button type="primary" :disabled="!selected" @click="changeVisible = true">
              变更状态
            </el-button>
          </div>
          <el-table
            v-loading="loading"
            :data="list"
            border
            highlight-current-row
            @current-change="onCurrentChange"
          >
            <el-table-column prop="assetCode" label="编号" min-width="120" />
            <el-table-column prop="assetName" label="名称" min-width="140" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="assetStatusTagType(row.status)" size="small">
                  {{ assetStatusLabel(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="locationName" label="位置" min-width="120" />
          </el-table>
          <div class="pagination-wrap">
            <el-pagination
              v-model:current-page="query.current"
              v-model:page-size="query.size"
              :total="total"
              layout="total, prev, pager, next"
              background
              @current-change="loadData"
            />
          </div>
        </div>
      </el-col>
      <el-col :span="10">
        <div class="page-card">
          <div class="title mb-12">状态流水</div>
          <el-timeline v-if="logs.length">
            <el-timeline-item
              v-for="item in logs"
              :key="item.id"
              :timestamp="formatDateTime(item.createTime)"
              placement="top"
            >
              {{ assetStatusLabel(item.fromStatus) }} → {{ assetStatusLabel(item.toStatus) }}
              <div class="log-remark">{{ item.remark || '-' }}</div>
              <div class="log-meta">{{ item.createBy || '' }} · {{ item.bizType || '手工' }}</div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="选择资产查看流水" />
        </div>
      </el-col>
    </el-row>

    <StatusChangeDialog
      v-if="selected"
      v-model:visible="changeVisible"
      :asset-id="selected.id"
      :current-status="selected.status"
      @success="onStatusChanged"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { fetchAssets, fetchAssetStatusLogs } from '@/api/asset'
import StatusChangeDialog from '@/components/status/StatusChangeDialog.vue'
import type { Asset, AssetQuery, AssetStatusLog } from '@/types/asset'
import { ASSET_STATUS_MAP } from '@/types/common'
import {
  assetStatusLabel,
  assetStatusTagType,
  formatDateTime,
} from '@/utils/format'

const loading = ref(false)
const list = ref<Asset[]>([])
const total = ref(0)
const selected = ref<Asset | null>(null)
const logs = ref<AssetStatusLog[]>([])
const changeVisible = ref(false)
const query = reactive<AssetQuery>({
  current: 1,
  size: 10,
  assetCode: '',
  assetName: '',
  status: undefined,
})

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchAssets({ ...query })
    list.value = res.records || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

async function loadLogs(assetId: number): Promise<void> {
  logs.value = await fetchAssetStatusLogs(assetId).catch(() => [])
}

function onCurrentChange(row: Asset | null): void {
  selected.value = row
  if (row) loadLogs(row.id)
  else logs.value = []
}

function onStatusChanged(): void {
  loadData()
  if (selected.value) loadLogs(selected.value.id)
}

function handleSearch(): void {
  query.current = 1
  loadData()
}

function handleReset(): void {
  query.assetCode = ''
  query.assetName = ''
  query.status = undefined
  handleSearch()
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.title {
  font-weight: 600;
}
.mb-12 {
  margin-bottom: 12px;
}
.log-remark {
  color: $text-secondary;
  margin-top: 4px;
}
.log-meta {
  font-size: 12px;
  color: #94a3b8;
  margin-top: 2px;
}
</style>
