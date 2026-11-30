<template>
  <div>
    <div class="page-card">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="批次号">
          <el-input v-model="query.batchNo" clearable />
        </el-form-item>
        <el-form-item label="编码类型">
          <el-select v-model="query.codeType" clearable style="width: 140px">
            <el-option
              v-for="(label, value) in CODE_TYPE_MAP"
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
        <div>
          <el-button type="primary" @click="batchVisible = true">批量编码</el-button>
          <el-button @click="bindVisible = true">绑定编码</el-button>
          <el-button @click="quickVisible = true">快速登记</el-button>
        </div>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="batchNo" label="批次号" min-width="140" />
        <el-table-column prop="prefix" label="前缀" width="120" />
        <el-table-column prop="startNo" label="起始号" width="90" />
        <el-table-column prop="quantity" label="数量" width="90" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">{{ codeTypeLabel(row.codeType) }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.createTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handlePrint(row)">打印预览</el-button>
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

    <el-dialog v-model="printVisible" title="打印预览数据" width="720px">
      <el-table :data="printItems" border max-height="420">
        <el-table-column prop="code" label="编码" min-width="160" />
        <el-table-column label="类型" width="100">
          <template #default="{ row }">{{ codeTypeLabel(row.codeType) }}</template>
        </el-table-column>
        <el-table-column prop="assetCode" label="资产编号" min-width="120" />
        <el-table-column prop="assetName" label="资产名称" min-width="140" />
        <el-table-column prop="label" label="标签" min-width="120" />
      </el-table>
    </el-dialog>

    <BatchFormDialog v-model:visible="batchVisible" @success="loadData" />
    <BindDialog v-model:visible="bindVisible" @success="loadData" />
    <QuickRegisterDialog
      v-model:visible="quickVisible"
      :categories="categories"
      :locations="locations"
      @success="loadData"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchCodeBatches, generatePrintData } from '@/api/code'
import { fetchCategories } from '@/api/asset'
import { fetchLocationTree } from '@/api/location'
import BatchFormDialog from '@/components/code/BatchFormDialog.vue'
import BindDialog from '@/components/code/BindDialog.vue'
import QuickRegisterDialog from '@/components/code/QuickRegisterDialog.vue'
import type { CodeBatch, CodeBatchQuery, PrintItem } from '@/types/code'
import type { AssetCategory } from '@/types/asset'
import type { LocationNode } from '@/types/location'
import { CODE_TYPE_MAP } from '@/types/common'
import { codeTypeLabel, formatDateTime } from '@/utils/format'

const loading = ref(false)
const list = ref<CodeBatch[]>([])
const total = ref(0)
const batchVisible = ref(false)
const bindVisible = ref(false)
const quickVisible = ref(false)
const printVisible = ref(false)
const printItems = ref<PrintItem[]>([])
const categories = ref<AssetCategory[]>([])
const locations = ref<LocationNode[]>([])

const query = reactive<CodeBatchQuery>({
  current: 1,
  size: 10,
  batchNo: '',
  codeType: undefined,
})

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchCodeBatches({ ...query })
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
  query.batchNo = ''
  query.codeType = undefined
  handleSearch()
}

async function handlePrint(row: CodeBatch): Promise<void> {
  printItems.value = await generatePrintData(row.id)
  printVisible.value = true
  ElMessage.success(`已生成 ${printItems.value.length} 条打印数据`)
}

onMounted(async () => {
  categories.value = await fetchCategories().catch(() => [])
  locations.value = await fetchLocationTree().catch(() => [])
  loadData()
})
</script>
