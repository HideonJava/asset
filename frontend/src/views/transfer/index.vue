<template>
  <div>
    <div class="page-card">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="调拨单号">
          <el-input v-model="query.transferNo" clearable />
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
        <el-button type="primary" @click="openCreate">新增调拨</el-button>
      </div>
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="transferNo" label="单号" min-width="140" />
        <el-table-column prop="fromLocationName" label="调出位置" min-width="120" />
        <el-table-column prop="toLocationName" label="调入位置" min-width="120" />
        <el-table-column prop="reason" label="原因" min-width="160" show-overflow-tooltip />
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
        <el-table-column label="操作" width="320" fixed="right">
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
              type="primary"
              @click="runAction(row.id, 'submit')"
            >
              提交
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              link
              type="success"
              @click="runAction(row.id, 'approve')"
            >
              审批
            </el-button>
            <el-button
              v-if="row.status === 'pending'"
              link
              type="danger"
              @click="runAction(row.id, 'reject')"
            >
              驳回
            </el-button>
            <el-button
              v-if="row.status === 'approved'"
              link
              type="warning"
              @click="runAction(row.id, 'execute')"
            >
              执行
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

    <TransferFormDialog
      v-model:visible="dialogVisible"
      :data="current"
      :locations="locations"
      @success="loadData"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  approveTransfer,
  deleteTransfer,
  executeTransfer,
  fetchTransfers,
  rejectTransfer,
  submitTransfer,
} from '@/api/transfer'
import { fetchLocationTree } from '@/api/location'
import TransferFormDialog from '@/components/transfer/TransferFormDialog.vue'
import type { Transfer, TransferQuery } from '@/types/transfer'
import type { LocationNode } from '@/types/location'
import { DOCUMENT_STATUS_MAP } from '@/types/common'
import {
  documentStatusLabel,
  documentStatusTagType,
  formatDateTime,
} from '@/utils/format'

const loading = ref(false)
const list = ref<Transfer[]>([])
const total = ref(0)
const locations = ref<LocationNode[]>([])
const dialogVisible = ref(false)
const current = ref<Transfer | null>(null)
const query = reactive<TransferQuery>({ current: 1, size: 10, transferNo: '', status: undefined })

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchTransfers({ ...query })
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
  query.transferNo = ''
  query.status = undefined
  handleSearch()
}

function openCreate(): void {
  current.value = null
  dialogVisible.value = true
}

function openEdit(row: Transfer): void {
  current.value = row
  dialogVisible.value = true
}

async function runAction(
  id: number,
  action: 'submit' | 'approve' | 'reject' | 'execute',
): Promise<void> {
  const labels = { submit: '提交', approve: '审批通过', reject: '驳回', execute: '执行' }
  await ElMessageBox.confirm(`确认${labels[action]}该调拨单？`, '提示', { type: 'warning' })
  if (action === 'submit') await submitTransfer(id)
  if (action === 'approve') await approveTransfer(id)
  if (action === 'reject') await rejectTransfer(id)
  if (action === 'execute') await executeTransfer(id)
  ElMessage.success('操作成功')
  loadData()
}

async function handleDelete(row: Transfer): Promise<void> {
  await ElMessageBox.confirm(`确认删除调拨单 ${row.transferNo}？`, '提示', { type: 'warning' })
  await deleteTransfer(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(async () => {
  locations.value = await fetchLocationTree().catch(() => [])
  loadData()
})
</script>
