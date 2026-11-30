<template>
  <div class="asset-page">
    <div class="page-card">
      <el-form :model="query" inline class="search-form" @submit.prevent>
        <el-form-item label="资产编号">
          <el-input v-model="query.assetCode" clearable placeholder="编号" />
        </el-form-item>
        <el-form-item label="资产名称">
          <el-input v-model="query.assetName" clearable placeholder="名称" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 140px">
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
            placeholder="全部"
            style="width: 180px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="page-card">
      <div class="table-toolbar">
        <div>
          <el-button type="primary" @click="openCreate">新增</el-button>
          <el-button type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
            批量删除
          </el-button>
        </div>
        <el-button @click="loadData">刷新</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="list"
        border
        stripe
        @selection-change="onSelectionChange"
      >
        <el-table-column type="selection" width="48" />
        <el-table-column prop="assetCode" label="资产编号" min-width="130" />
        <el-table-column prop="assetName" label="名称" min-width="140" />
        <el-table-column prop="categoryName" label="类别" width="120" />
        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <el-image
              v-if="row.imageUrl"
              :src="row.imageUrl"
              :preview-src-list="[row.imageUrl]"
              fit="cover"
              style="width: 40px; height: 40px; border-radius: 4px"
            />
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="brand" label="品牌" width="100" />
        <el-table-column prop="model" label="型号" width="100" />
        <el-table-column label="原值" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.purchasePrice) }}</template>
        </el-table-column>
        <el-table-column label="净值" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.netValue) }}</template>
        </el-table-column>
        <el-table-column prop="locationName" label="位置" min-width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="assetStatusTagType(row.status)" size="small">
              {{ assetStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.current"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <AssetFormDialog
      v-model:visible="dialogVisible"
      :data="current"
      :categories="categories"
      :locations="locations"
      @success="loadData"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  batchDeleteAssets,
  deleteAsset,
  fetchAssets,
  fetchCategories,
} from '@/api/asset'
import { fetchLocationTree } from '@/api/location'
import AssetFormDialog from '@/components/asset/AssetFormDialog.vue'
import type { Asset, AssetCategory, AssetQuery } from '@/types/asset'
import type { LocationNode } from '@/types/location'
import { ASSET_STATUS_MAP } from '@/types/common'
import {
  assetStatusLabel,
  assetStatusTagType,
  formatMoney,
} from '@/utils/format'

const loading = ref(false)
const list = ref<Asset[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])
const categories = ref<AssetCategory[]>([])
const locations = ref<LocationNode[]>([])
const dialogVisible = ref(false)
const current = ref<Asset | null>(null)

const query = reactive<AssetQuery>({
  current: 1,
  size: 10,
  assetCode: '',
  assetName: '',
  status: undefined,
  categoryId: undefined,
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

function handleSearch(): void {
  query.current = 1
  loadData()
}

function handleReset(): void {
  query.assetCode = ''
  query.assetName = ''
  query.status = undefined
  query.categoryId = undefined
  handleSearch()
}

function onSelectionChange(rows: Asset[]): void {
  selectedIds.value = rows.map((r) => r.id)
}

function openCreate(): void {
  current.value = null
  dialogVisible.value = true
}

function openEdit(row: Asset): void {
  current.value = row
  dialogVisible.value = true
}

async function handleDelete(row: Asset): Promise<void> {
  await ElMessageBox.confirm(`确认删除资产「${row.assetName}」？`, '提示', { type: 'warning' })
  await deleteAsset(row.id)
  ElMessage.success('删除成功')
  loadData()
}

async function handleBatchDelete(): Promise<void> {
  await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 条资产？`, '提示', {
    type: 'warning',
  })
  await batchDeleteAssets(selectedIds.value)
  ElMessage.success('批量删除成功')
  loadData()
}

onMounted(async () => {
  const [cats, locs] = await Promise.all([
    fetchCategories().catch(() => [] as AssetCategory[]),
    fetchLocationTree().catch(() => [] as LocationNode[]),
  ])
  categories.value = cats
  locations.value = locs
  loadData()
})
</script>
