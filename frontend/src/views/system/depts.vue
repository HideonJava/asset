<template>
  <div>
    <div class="page-card">
      <div class="table-toolbar">
        <div>
          <el-button type="primary" @click="openCreate()">新增部门</el-button>
          <el-button @click="toggleExpand">{{ expanded ? '折叠全部' : '展开全部' }}</el-button>
        </div>
      </div>
      <el-table
        v-loading="loading"
        :data="list"
        border
        stripe
        row-key="id"
        :default-expand-all="expanded"
        :key="tableKey"
        :tree-props="{ children: 'children' }"
      >
        <el-table-column prop="deptName" label="部门名称" min-width="180" />
        <el-table-column prop="deptCode" label="部门编码" min-width="120" />
        <el-table-column prop="leader" label="负责人" width="120" />
        <el-table-column prop="phone" label="电话" width="140" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openCreate(row)">新增</el-button>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑部门' : '新增部门'"
      width="520px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="上级部门" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            :props="{ label: 'deptName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="顶级部门"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" />
        </el-form-item>
        <el-form-item label="部门编码" prop="deptCode">
          <el-input v-model="form.deptCode" />
        </el-form-item>
        <el-form-item label="负责人" prop="leader">
          <el-input v-model="form.leader" />
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createDept, deleteDept, fetchDepts, updateDept } from '@/api/system'
import type { DeptForm, SysDept } from '@/types/system'

const loading = ref(false)
const saving = ref(false)
const list = ref<SysDept[]>([])
const expanded = ref(true)
const tableKey = ref(0)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()

const form = reactive<DeptForm>({
  parentId: null,
  deptName: '',
  deptCode: '',
  sort: 0,
  leader: '',
  phone: '',
  status: 1,
})

const rules: FormRules<DeptForm> = {
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }],
}

const parentOptions = computed(() => [
  { id: 0, deptName: '顶级部门', children: list.value },
])

async function loadData(): Promise<void> {
  loading.value = true
  try {
    list.value = await fetchDepts()
  } finally {
    loading.value = false
  }
}

function toggleExpand(): void {
  expanded.value = !expanded.value
  tableKey.value += 1
}

function resetForm(parentId: number | null = null): void {
  Object.assign(form, {
    id: undefined,
    parentId,
    deptName: '',
    deptCode: '',
    sort: 0,
    leader: '',
    phone: '',
    status: 1,
  })
}

function openCreate(parent?: SysDept): void {
  resetForm(parent ? parent.id : null)
  dialogVisible.value = true
}

function openEdit(row: SysDept): void {
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId === 0 ? null : row.parentId,
    deptName: row.deptName,
    deptCode: row.deptCode || '',
    sort: row.sort ?? 0,
    leader: row.leader || '',
    phone: row.phone || '',
    status: row.status ?? 1,
  })
  dialogVisible.value = true
}

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  const payload: DeptForm = {
    ...form,
    parentId: form.parentId == null || form.parentId === 0 ? 0 : form.parentId,
  }
  saving.value = true
  try {
    if (form.id) await updateDept(form.id, payload)
    else await createDept(payload)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row: SysDept): Promise<void> {
  await ElMessageBox.confirm(`确认删除部门 ${row.deptName}？`, '提示', { type: 'warning' })
  await deleteDept(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
