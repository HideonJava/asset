<template>
  <div class="dicts-layout">
    <div class="page-card dict-type-panel">
      <div class="table-toolbar">
        <span class="panel-title">字典类型</span>
        <el-button type="primary" @click="openTypeCreate">新增</el-button>
      </div>
      <el-form :model="typeQuery" inline class="search-form">
        <el-form-item>
          <el-input v-model="typeQuery.dictName" clearable placeholder="字典名称" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleTypeSearch">查询</el-button>
        </el-form-item>
      </el-form>
      <el-table
        v-loading="typeLoading"
        :data="typeList"
        border
        stripe
        highlight-current-row
        @current-change="handleTypeSelect"
      >
        <el-table-column prop="dictName" label="名称" min-width="100" show-overflow-tooltip />
        <el-table-column prop="dictType" label="类型" min-width="110" show-overflow-tooltip />
        <el-table-column label="状态" width="70">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="openTypeEdit(row)">编辑</el-button>
            <el-button link type="danger" @click.stop="handleTypeDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="typeQuery.current"
          v-model:page-size="typeQuery.size"
          :total="typeTotal"
          :page-sizes="[10, 20]"
          layout="total, prev, pager, next"
          background
          small
          @size-change="loadTypes"
          @current-change="loadTypes"
        />
      </div>
    </div>

    <div class="page-card dict-data-panel">
      <div class="table-toolbar">
        <span class="panel-title">
          字典数据
          <template v-if="currentType">（{{ currentType.dictName }}）</template>
        </span>
        <el-button type="primary" :disabled="!currentType" @click="openDataCreate">
          新增
        </el-button>
      </div>
      <el-table v-loading="dataLoading" :data="dataList" border stripe>
        <el-table-column prop="dictLabel" label="标签" min-width="120" />
        <el-table-column prop="dictValue" label="键值" min-width="120" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDataEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDataDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!currentType && !dataLoading" description="请选择左侧字典类型" />
    </div>

    <el-dialog
      v-model="typeDialogVisible"
      :title="typeForm.id ? '编辑字典类型' : '新增字典类型'"
      width="480px"
      destroy-on-close
    >
      <el-form ref="typeFormRef" :model="typeForm" :rules="typeRules" label-width="90px">
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="typeForm.dictName" />
        </el-form-item>
        <el-form-item label="字典类型" prop="dictType">
          <el-input v-model="typeForm.dictType" :disabled="!!typeForm.id" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="typeForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="typeForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="typeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="typeSaving" @click="handleTypeSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="dataDialogVisible"
      :title="dataForm.id ? '编辑字典数据' : '新增字典数据'"
      width="480px"
      destroy-on-close
    >
      <el-form ref="dataFormRef" :model="dataForm" :rules="dataRules" label-width="90px">
        <el-form-item label="字典类型">
          <el-input :model-value="dataForm.dictType" disabled />
        </el-form-item>
        <el-form-item label="数据标签" prop="dictLabel">
          <el-input v-model="dataForm.dictLabel" />
        </el-form-item>
        <el-form-item label="数据键值" prop="dictValue">
          <el-input v-model="dataForm.dictValue" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="dataForm.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="dataForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="dataForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="dataSaving" @click="handleDataSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createDictData,
  createDictType,
  deleteDictData,
  deleteDictType,
  fetchDictData,
  fetchDictTypes,
  updateDictData,
  updateDictType,
} from '@/api/system'
import type {
  DictDataForm,
  DictTypeForm,
  DictTypeQuery,
  SysDictData,
  SysDictType,
} from '@/types/system'

const typeLoading = ref(false)
const dataLoading = ref(false)
const typeSaving = ref(false)
const dataSaving = ref(false)
const typeList = ref<SysDictType[]>([])
const dataList = ref<SysDictData[]>([])
const typeTotal = ref(0)
const currentType = ref<SysDictType | null>(null)
const typeDialogVisible = ref(false)
const dataDialogVisible = ref(false)
const typeFormRef = ref<FormInstance>()
const dataFormRef = ref<FormInstance>()

const typeQuery = reactive<DictTypeQuery>({
  current: 1,
  size: 10,
  dictName: '',
})

const typeForm = reactive<DictTypeForm>({
  dictType: '',
  dictName: '',
  status: 1,
  remark: '',
})

const dataForm = reactive<DictDataForm>({
  dictType: '',
  dictLabel: '',
  dictValue: '',
  sort: 0,
  status: 1,
  remark: '',
})

const typeRules: FormRules<DictTypeForm> = {
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }],
  dictType: [{ required: true, message: '请输入字典类型', trigger: 'blur' }],
}

const dataRules: FormRules<DictDataForm> = {
  dictLabel: [{ required: true, message: '请输入数据标签', trigger: 'blur' }],
  dictValue: [{ required: true, message: '请输入数据键值', trigger: 'blur' }],
}

async function loadTypes(): Promise<void> {
  typeLoading.value = true
  try {
    const res = await fetchDictTypes({ ...typeQuery })
    typeList.value = res.records || []
    typeTotal.value = res.total || 0
    if (currentType.value) {
      const still = typeList.value.find((t) => t.id === currentType.value!.id)
      if (!still) {
        currentType.value = null
        dataList.value = []
      }
    }
  } finally {
    typeLoading.value = false
  }
}

function handleTypeSearch(): void {
  typeQuery.current = 1
  loadTypes()
}

async function loadDataList(dictType: string): Promise<void> {
  dataLoading.value = true
  try {
    dataList.value = await fetchDictData(dictType)
  } finally {
    dataLoading.value = false
  }
}

function handleTypeSelect(row: SysDictType | null): void {
  currentType.value = row
  if (row) loadDataList(row.dictType)
  else dataList.value = []
}

function openTypeCreate(): void {
  Object.assign(typeForm, {
    id: undefined,
    dictType: '',
    dictName: '',
    status: 1,
    remark: '',
  })
  typeDialogVisible.value = true
}

function openTypeEdit(row: SysDictType): void {
  Object.assign(typeForm, {
    id: row.id,
    dictType: row.dictType,
    dictName: row.dictName,
    status: row.status,
    remark: row.remark || '',
  })
  typeDialogVisible.value = true
}

async function handleTypeSubmit(): Promise<void> {
  const valid = await typeFormRef.value?.validate().catch(() => false)
  if (!valid) return
  typeSaving.value = true
  try {
    if (typeForm.id) await updateDictType(typeForm.id, typeForm)
    else await createDictType(typeForm)
    ElMessage.success('保存成功')
    typeDialogVisible.value = false
    loadTypes()
  } finally {
    typeSaving.value = false
  }
}

async function handleTypeDelete(row: SysDictType): Promise<void> {
  await ElMessageBox.confirm(`确认删除字典类型 ${row.dictName}？`, '提示', { type: 'warning' })
  await deleteDictType(row.id)
  ElMessage.success('删除成功')
  if (currentType.value?.id === row.id) {
    currentType.value = null
    dataList.value = []
  }
  loadTypes()
}

function openDataCreate(): void {
  if (!currentType.value) return
  Object.assign(dataForm, {
    id: undefined,
    dictType: currentType.value.dictType,
    dictLabel: '',
    dictValue: '',
    sort: 0,
    status: 1,
    remark: '',
  })
  dataDialogVisible.value = true
}

function openDataEdit(row: SysDictData): void {
  Object.assign(dataForm, {
    id: row.id,
    dictType: row.dictType,
    dictLabel: row.dictLabel,
    dictValue: row.dictValue,
    sort: row.sort ?? 0,
    status: row.status ?? 1,
    remark: row.remark || '',
  })
  dataDialogVisible.value = true
}

async function handleDataSubmit(): Promise<void> {
  const valid = await dataFormRef.value?.validate().catch(() => false)
  if (!valid) return
  dataSaving.value = true
  try {
    if (dataForm.id) await updateDictData(dataForm.id, dataForm)
    else await createDictData(dataForm)
    ElMessage.success('保存成功')
    dataDialogVisible.value = false
    if (currentType.value) loadDataList(currentType.value.dictType)
  } finally {
    dataSaving.value = false
  }
}

async function handleDataDelete(row: SysDictData): Promise<void> {
  await ElMessageBox.confirm(`确认删除字典数据 ${row.dictLabel}？`, '提示', { type: 'warning' })
  await deleteDictData(row.id)
  ElMessage.success('删除成功')
  if (currentType.value) loadDataList(currentType.value.dictType)
}

onMounted(loadTypes)
</script>

<style scoped lang="scss">
.dicts-layout {
  display: grid;
  grid-template-columns: 420px 1fr;
  gap: 16px;
  align-items: start;
}

.panel-title {
  font-weight: 600;
  color: var(--el-text-color-primary);
}

@media (max-width: 960px) {
  .dicts-layout {
    grid-template-columns: 1fr;
  }
}
</style>
