<template>
  <div>
    <div class="page-card">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="报废单号">
          <el-input v-model="query.scrapNo" clearable />
        </el-form-item>
        <el-form-item label="资产编号">
          <el-input v-model="query.assetCode" clearable />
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
        <el-button type="primary" @click="openCreate">新建报废</el-button>
      </div>
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="scrapNo" label="单号" min-width="140" />
        <el-table-column prop="assetCode" label="资产编号" width="130" />
        <el-table-column prop="assetName" label="资产名称" min-width="140" />
        <el-table-column prop="reason" label="原因" min-width="180" show-overflow-tooltip />
        <el-table-column label="残值" width="110" align="right">
          <template #default="{ row }">{{ formatMoney(row.residualValue) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="documentStatusTagType(row.status)" size="small">
              {{ documentStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="340" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'draft'" link type="primary" @click="openEdit(row)">
              编辑
            </el-button>
            <el-button
              v-if="row.status === 'draft'"
              link
              type="primary"
              @click="run('submit', row.id)"
            >
              提交
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              link
              type="success"
              @click="run('approve', row.id)"
            >
              审批
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              link
              type="danger"
              @click="run('reject', row.id)"
            >
              驳回
            </el-button>
            <el-button
              v-if="row.status === 'approved'"
              link
              type="warning"
              @click="run('execute', row.id)"
            >
              执行
            </el-button>
            <el-button
              v-if="row.status === 'done'"
              link
              type="info"
              @click="run('close', row.id)"
            >
              关闭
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
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <ScrapFormDialog v-model:visible="dialogVisible" :data="current" @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  approveScrap,
  closeScrap,
  deleteScrap,
  executeScrap,
  fetchScraps,
  rejectScrap,
  submitScrap,
} from '@/api/workflow'
import ScrapFormDialog from '@/components/scrap/ScrapFormDialog.vue'
import type { ScrapOrder, ScrapQuery } from '@/types/workflow'
import { DOCUMENT_STATUS_MAP } from '@/types/common'
import {
  documentStatusLabel,
  documentStatusTagType,
  formatMoney,
} from '@/utils/format'

const loading = ref(false)
const list = ref<ScrapOrder[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const current = ref<ScrapOrder | null>(null)
const query = reactive<ScrapQuery>({
  current: 1,
  size: 10,
  scrapNo: '',
  assetCode: '',
  status: undefined,
})

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchScraps({ ...query })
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
  query.scrapNo = ''
  query.assetCode = ''
  query.status = undefined
  handleSearch()
}

function openCreate(): void {
  current.value = null
  dialogVisible.value = true
}

function openEdit(row: ScrapOrder): void {
  current.value = row
  dialogVisible.value = true
}

async function run(
  action: 'submit' | 'approve' | 'reject' | 'execute' | 'close',
  id: number,
): Promise<void> {
  const map = {
    submit: '提交',
    approve: '审批',
    reject: '驳回',
    execute: '执行',
    close: '关闭',
  }
  await ElMessageBox.confirm(`确认${map[action]}？`, '提示', { type: 'warning' })
  if (action === 'submit') await submitScrap(id)
  if (action === 'approve') await approveScrap(id)
  if (action === 'reject') await rejectScrap(id)
  if (action === 'execute') await executeScrap(id)
  if (action === 'close') await closeScrap(id)
  ElMessage.success('操作成功')
  loadData()
}

async function handleDelete(row: ScrapOrder): Promise<void> {
  await ElMessageBox.confirm(`确认删除 ${row.scrapNo}？`, '提示', { type: 'warning' })
  await deleteScrap(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
