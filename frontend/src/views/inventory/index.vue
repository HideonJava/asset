<template>
  <div>
    <div class="page-card">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="盘点单号">
          <el-input v-model="query.inventoryNo" clearable />
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="query.title" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable style="width: 140px">
            <el-option
              v-for="(label, value) in DOCUMENT_STATUS_MAP"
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

    <div class="page-card">
      <div class="table-toolbar">
        <el-button type="primary" @click="openCreate">新建任务</el-button>
      </div>
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="inventoryNo" label="单号" min-width="140" />
        <el-table-column prop="title" label="标题" min-width="160" />
        <el-table-column prop="scopeName" label="范围" min-width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="documentStatusTagType(row.status)" size="small">
              {{ documentStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="360" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'draft'"
              link
              type="primary"
              @click="openEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="row.status === 'draft'"
              link
              type="success"
              @click="handleStart(row)"
            >
              开始
            </el-button>
            <el-button
              v-if="row.status === 'processing' || row.status === 'executing'"
              link
              type="primary"
              @click="openScan(row)"
            >
              扫码录入
            </el-button>
            <el-button link type="warning" @click="openDiff(row)">差异</el-button>
            <el-button
              v-if="row.status === 'processing' || row.status === 'executing'"
              link
              type="success"
              @click="handleComplete(row)"
            >
              完成
            </el-button>
            <el-button
              v-if="row.status === 'draft'"
              link
              type="danger"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.current"
          v-model:page-size="query.size"
          :total="total"
          layout="total, sizes, prev, pager, next"
          :page-sizes="[10, 20, 50]"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <InventoryFormDialog
      v-model:visible="dialogVisible"
      :data="current"
      :locations="locations"
      :categories="categories"
      @success="loadData"
    />

    <el-dialog v-model="scanVisible" title="扫码录入" width="420px">
      <el-form @submit.prevent="handleScan">
        <el-form-item label="编码">
          <el-input v-model="scanCode" placeholder="扫描条码/RFID" autofocus />
        </el-form-item>
        <el-button type="primary" :loading="scanning" @click="handleScan">录入</el-button>
      </el-form>
    </el-dialog>

    <el-dialog v-model="diffVisible" title="盘点差异分析" width="860px">
      <el-descriptions :column="5" border class="mb-12">
        <el-descriptions-item label="合计">{{ diff?.total ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="正常">{{ diff?.normal ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="盘盈">{{ diff?.profit ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="盘亏">{{ diff?.loss ?? 0 }}</el-descriptions-item>
        <el-descriptions-item label="缺失">{{ diff?.missing ?? 0 }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="diff?.items || []" border max-height="400">
        <el-table-column prop="assetCode" label="资产编号" />
        <el-table-column prop="assetName" label="名称" />
        <el-table-column prop="bookLocationName" label="账面位置" />
        <el-table-column prop="actualLocationName" label="实盘位置" />
        <el-table-column prop="result" label="结果" width="90" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  completeInventory,
  deleteInventory,
  fetchInventories,
  getInventoryDiff,
  scanInventory,
  startInventory,
} from '@/api/inventory'
import { fetchCategories } from '@/api/asset'
import { fetchLocationTree } from '@/api/location'
import InventoryFormDialog from '@/components/inventory/InventoryFormDialog.vue'
import type { InventoryDiff, InventoryQuery, InventoryTask } from '@/types/inventory'
import type { AssetCategory } from '@/types/asset'
import type { LocationNode } from '@/types/location'
import { DOCUMENT_STATUS_MAP } from '@/types/common'
import {
  documentStatusLabel,
  documentStatusTagType,
  formatDateTime,
} from '@/utils/format'

const loading = ref(false)
const list = ref<InventoryTask[]>([])
const total = ref(0)
const locations = ref<LocationNode[]>([])
const categories = ref<AssetCategory[]>([])
const dialogVisible = ref(false)
const current = ref<InventoryTask | null>(null)
const scanVisible = ref(false)
const scanning = ref(false)
const scanCode = ref('')
const scanTaskId = ref<number>()
const diffVisible = ref(false)
const diff = ref<InventoryDiff | null>(null)

const query = reactive<InventoryQuery>({
  current: 1,
  size: 10,
  inventoryNo: '',
  title: '',
  status: '',
})

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchInventories({ ...query })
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
  query.inventoryNo = ''
  query.title = ''
  query.status = ''
  handleSearch()
}

function openCreate(): void {
  current.value = null
  dialogVisible.value = true
}

function openEdit(row: InventoryTask): void {
  current.value = row
  dialogVisible.value = true
}

async function handleStart(row: InventoryTask): Promise<void> {
  await ElMessageBox.confirm('确认开始盘点？', '提示', { type: 'warning' })
  await startInventory(row.id)
  ElMessage.success('已开始')
  loadData()
}

function openScan(row: InventoryTask): void {
  scanTaskId.value = row.id
  scanCode.value = ''
  scanVisible.value = true
}

async function handleScan(): Promise<void> {
  if (!scanTaskId.value || !scanCode.value) return
  scanning.value = true
  try {
    await scanInventory(scanTaskId.value, { codeValue: scanCode.value })
    ElMessage.success('录入成功')
    scanCode.value = ''
  } finally {
    scanning.value = false
  }
}

async function openDiff(row: InventoryTask): Promise<void> {
  diff.value = await getInventoryDiff(row.id)
  diffVisible.value = true
}

async function handleComplete(row: InventoryTask): Promise<void> {
  await ElMessageBox.confirm('确认完成盘点并处理盈亏？', '提示', { type: 'warning' })
  await completeInventory(row.id)
  ElMessage.success('盘点已完成')
  loadData()
}

async function handleDelete(row: InventoryTask): Promise<void> {
  await ElMessageBox.confirm(`确认删除任务 ${row.inventoryNo}？`, '提示', { type: 'warning' })
  await deleteInventory(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(async () => {
  locations.value = await fetchLocationTree().catch(() => [])
  categories.value = await fetchCategories().catch(() => [])
  loadData()
})
</script>

<style scoped>
.mb-12 {
  margin-bottom: 12px;
}
</style>
