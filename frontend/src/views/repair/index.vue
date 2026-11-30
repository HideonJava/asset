<template>
  <div>
    <div class="page-card">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="报修单号">
          <el-input v-model="query.repairNo" clearable />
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
        <el-button type="primary" @click="openCreate">新建报修</el-button>
      </div>
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="repairNo" label="单号" min-width="140" />
        <el-table-column prop="assetCode" label="资产编号" width="130" />
        <el-table-column prop="assetName" label="资产名称" min-width="140" />
        <el-table-column prop="faultDesc" label="故障描述" min-width="180" show-overflow-tooltip />
        <el-table-column prop="assignee" label="维修人" width="100" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="documentStatusTagType(row.status)" size="small">
              {{ documentStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="360" fixed="right">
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
              v-if="row.status === 'approved' || row.status === 'processing'"
              link
              type="warning"
              @click="run('execute', row.id)"
            >
              完工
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

    <RepairFormDialog v-model:visible="dialogVisible" :data="current" @success="loadData" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  approveRepair,
  closeRepair,
  deleteRepair,
  executeRepair,
  fetchRepairs,
  rejectRepair,
  submitRepair,
} from '@/api/workflow'
import RepairFormDialog from '@/components/repair/RepairFormDialog.vue'
import type { RepairOrder, RepairQuery } from '@/types/workflow'
import { DOCUMENT_STATUS_MAP } from '@/types/common'
import { documentStatusLabel, documentStatusTagType } from '@/utils/format'

const loading = ref(false)
const list = ref<RepairOrder[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const current = ref<RepairOrder | null>(null)
const query = reactive<RepairQuery>({
  current: 1,
  size: 10,
  repairNo: '',
  assetCode: '',
  status: undefined,
})

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchRepairs({ ...query })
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
  query.repairNo = ''
  query.assetCode = ''
  query.status = undefined
  handleSearch()
}

function openCreate(): void {
  current.value = null
  dialogVisible.value = true
}

function openEdit(row: RepairOrder): void {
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
    execute: '完工',
    close: '关闭',
  }
  await ElMessageBox.confirm(`确认${map[action]}？`, '提示', { type: 'warning' })
  if (action === 'submit') await submitRepair(id)
  if (action === 'approve') await approveRepair(id)
  if (action === 'reject') await rejectRepair(id)
  if (action === 'execute') await executeRepair(id)
  if (action === 'close') await closeRepair(id)
  ElMessage.success('操作成功')
  loadData()
}

async function handleDelete(row: RepairOrder): Promise<void> {
  await ElMessageBox.confirm(`确认删除 ${row.repairNo}？`, '提示', { type: 'warning' })
  await deleteRepair(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
