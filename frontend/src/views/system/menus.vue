<template>
  <div>
    <div class="page-card">
      <div class="table-toolbar">
        <div>
          <el-button type="primary" @click="openCreate()">新增菜单</el-button>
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
        <el-table-column prop="menuName" label="菜单名称" min-width="180" />
        <el-table-column prop="icon" label="图标" width="100" />
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="menuTypeTag(row.menuType)">
              {{ menuTypeLabel(row.menuType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="140" show-overflow-tooltip />
        <el-table-column prop="component" label="组件" min-width="140" show-overflow-tooltip />
        <el-table-column prop="perms" label="权限码" min-width="140" show-overflow-tooltip />
        <el-table-column prop="sort" label="排序" width="70" />
        <el-table-column label="可见" width="80">
          <template #default="{ row }">
            {{ row.visible === 1 ? '是' : '否' }}
          </template>
        </el-table-column>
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
      :title="form.id ? '编辑菜单' : '新增菜单'"
      width="600px"
      destroy-on-close
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            :props="{ label: 'menuName', value: 'id', children: 'children' }"
            check-strictly
            clearable
            placeholder="顶级菜单"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio value="M">目录</el-radio>
            <el-radio value="C">菜单</el-radio>
            <el-radio value="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'F'" label="路由路径" prop="path">
          <el-input v-model="form.path" placeholder="如 /system/users" />
        </el-form-item>
        <el-form-item v-if="form.menuType === 'C'" label="组件路径" prop="component">
          <el-input v-model="form.component" placeholder="如 system/users" />
        </el-form-item>
        <el-form-item label="权限码" prop="perms">
          <el-input v-model="form.perms" placeholder="如 system:user" />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'F'" label="图标" prop="icon">
          <el-input v-model="form.icon" placeholder="Element Plus 图标名，如 User" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'F'" label="是否可见" prop="visible">
          <el-radio-group v-model="form.visible">
            <el-radio :value="1">是</el-radio>
            <el-radio :value="0">否</el-radio>
          </el-radio-group>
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
import { createMenu, deleteMenu, fetchMenus, updateMenu } from '@/api/system'
import type { MenuForm, SysMenu } from '@/types/system'

const loading = ref(false)
const saving = ref(false)
const list = ref<SysMenu[]>([])
const expanded = ref(true)
const tableKey = ref(0)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()

const form = reactive<MenuForm>({
  parentId: null,
  menuName: '',
  menuType: 'C',
  path: '',
  component: '',
  perms: '',
  icon: '',
  sort: 0,
  visible: 1,
  status: 1,
})

const rules: FormRules<MenuForm> = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }],
}

const parentOptions = computed(() => [
  { id: 0, menuName: '顶级菜单', children: list.value },
])

function menuTypeLabel(type: string): string {
  if (type === 'M') return '目录'
  if (type === 'C') return '菜单'
  if (type === 'F') return '按钮'
  return type || '-'
}

function menuTypeTag(type: string): 'primary' | 'success' | 'info' | 'warning' {
  if (type === 'M') return 'primary'
  if (type === 'C') return 'success'
  if (type === 'F') return 'warning'
  return 'info'
}

function normalizeMenus(nodes: SysMenu[]): SysMenu[] {
  return (nodes || []).map((n) => ({
    ...n,
    menuName: n.menuName || n.name || '',
    perms: n.perms || n.permission || '',
    parentId: n.parentId === 0 ? null : n.parentId,
    children: n.children ? normalizeMenus(n.children) : undefined,
  }))
}

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchMenus()
    list.value = normalizeMenus(res || [])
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
    menuName: '',
    menuType: 'C',
    path: '',
    component: '',
    perms: '',
    icon: '',
    sort: 0,
    visible: 1,
    status: 1,
  })
}

function openCreate(parent?: SysMenu): void {
  resetForm(parent ? parent.id : null)
  dialogVisible.value = true
}

function openEdit(row: SysMenu): void {
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId === 0 ? null : row.parentId,
    menuName: row.menuName || row.name || '',
    menuType: row.menuType || 'C',
    path: row.path || '',
    component: row.component || '',
    perms: row.perms || row.permission || '',
    icon: row.icon || '',
    sort: row.sort ?? 0,
    visible: row.visible ?? 1,
    status: row.status ?? 1,
  })
  dialogVisible.value = true
}

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  const payload: MenuForm = {
    ...form,
    parentId: form.parentId == null || form.parentId === 0 ? 0 : form.parentId,
  }
  saving.value = true
  try {
    if (form.id) await updateMenu(form.id, payload)
    else await createMenu(payload)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    loadData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(row: SysMenu): Promise<void> {
  await ElMessageBox.confirm(`确认删除菜单 ${row.menuName || row.name}？`, '提示', {
    type: 'warning',
  })
  await deleteMenu(row.id)
  ElMessage.success('删除成功')
  loadData()
}

onMounted(loadData)
</script>
