<template>
  <div>
    <div class="page-card">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="角色名称">
          <el-input v-model="query.roleName" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="page-card">
      <div class="table-toolbar">
        <el-button type="primary" @click="openCreate">新增角色</el-button>
      </div>
      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="roleCode" label="角色编码" min-width="140" />
        <el-table-column prop="roleName" label="角色名称" min-width="140" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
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
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="form.id ? '编辑角色' : '新增角色'"
      width="560px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" />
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
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="菜单权限">
          <div class="menu-tree-wrap">
            <el-tree
              ref="menuTreeRef"
              :data="menuTree"
              show-checkbox
              node-key="id"
              :props="{ label: 'menuName', children: 'children' }"
              default-expand-all
            />
          </div>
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
import { nextTick, onMounted, reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage, ElMessageBox, type ElTree } from 'element-plus'
import {
  createRole,
  deleteRole,
  fetchMenus,
  fetchRoleDetail,
  fetchRoles,
  updateRole,
} from '@/api/system'
import type { RoleForm, RoleQuery, SysMenu, SysRole } from '@/types/system'

const loading = ref(false)
const saving = ref(false)
const list = ref<SysRole[]>([])
const total = ref(0)
const menuTree = ref<SysMenu[]>([])
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const menuTreeRef = ref<InstanceType<typeof ElTree>>()

const query = reactive<RoleQuery>({
  current: 1,
  size: 10,
  roleName: '',
})

const form = reactive<RoleForm>({
  roleCode: '',
  roleName: '',
  sort: 0,
  status: 1,
  remark: '',
  menuIds: [],
})

const rules: FormRules<RoleForm> = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
}

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchRoles({ ...query })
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
  query.roleName = ''
  handleSearch()
}

function resetForm(): void {
  Object.assign(form, {
    id: undefined,
    roleCode: '',
    roleName: '',
    sort: 0,
    status: 1,
    remark: '',
    menuIds: [],
  })
}

function openCreate(): void {
  resetForm()
  dialogVisible.value = true
  nextTick(() => menuTreeRef.value?.setCheckedKeys([]))
}

async function openEdit(row: SysRole): Promise<void> {
  resetForm()
  dialogVisible.value = true
  const detail = await fetchRoleDetail(row.id)
  Object.assign(form, {
    id: detail.role.id,
    roleCode: detail.role.roleCode,
    roleName: detail.role.roleName,
    sort: detail.role.sort ?? 0,
    status: detail.role.status,
    remark: detail.role.remark || '',
    menuIds: detail.menuIds || [],
  })
  await nextTick()
  menuTreeRef.value?.setCheckedKeys(detail.menuIds || [])
}

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  const checked = (menuTreeRef.value?.getCheckedKeys(false) || []) as number[]
  const half = (menuTreeRef.value?.getHalfCheckedKeys() || []) as number[]
  form.menuIds = [...checked, ...half]
  saving.value = true
  try {
    if (form.id) await updateRole(form.id, form)
    else await createRole(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row: SysRole): Promise<void> {
  await ElMessageBox.confirm(`确认删除角色 ${row.roleName}？`, '提示', { type: 'warning' })
  await deleteRole(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(async () => {
  menuTree.value = await fetchMenus().catch(() => [])
  loadData()
})
</script>

<style scoped lang="scss">
.menu-tree-wrap {
  width: 100%;
  max-height: 280px;
  overflow: auto;
  border: 1px solid var(--el-border-color);
  border-radius: 4px;
  padding: 8px;
}
</style>
