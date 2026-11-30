<template>
  <div>
    <div class="page-card">
      <el-form :model="query" inline class="search-form">
        <el-form-item label="用户名">
          <el-input v-model="query.username" clearable />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="query.realName" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable style="width: 120px">
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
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
          <el-button type="primary" @click="openCreate">新增用户</el-button>
          <el-button type="danger" :disabled="!selectedIds.length" @click="handleBatchDelete">
            批量删除
          </el-button>
        </div>
      </div>
      <el-table
        v-loading="loading"
        :data="list"
        border
        stripe
        @selection-change="(rows: SysUser[]) => (selectedIds = rows.map((r) => r.id))"
      >
        <el-table-column type="selection" width="48" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="realName" label="姓名" min-width="120" />
        <el-table-column prop="phone" label="手机" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="160" />
        <el-table-column prop="deptName" label="部门" width="120" />
        <el-table-column label="角色" min-width="160">
          <template #default="{ row }">
            {{ (row.roleNames || []).join('、') || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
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

    <UserFormDialog
      v-model:visible="dialogVisible"
      :data="current"
      :roles="roles"
      :depts="depts"
      @success="loadData"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  batchDeleteUsers,
  deleteUser,
  fetchDepts,
  fetchRolesAll,
  fetchUsers,
} from '@/api/system'
import UserFormDialog from '@/components/system/UserFormDialog.vue'
import type { SysDept, SysRole, SysUser, UserQuery } from '@/types/system'

const loading = ref(false)
const list = ref<SysUser[]>([])
const total = ref(0)
const selectedIds = ref<number[]>([])
const roles = ref<SysRole[]>([])
const depts = ref<SysDept[]>([])
const dialogVisible = ref(false)
const current = ref<SysUser | null>(null)
const query = reactive<UserQuery>({
  current: 1,
  size: 10,
  username: '',
  realName: '',
  status: undefined,
})

async function loadData(): Promise<void> {
  loading.value = true
  try {
    const res = await fetchUsers({ ...query })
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
  query.username = ''
  query.realName = ''
  query.status = undefined
  handleSearch()
}

function openCreate(): void {
  current.value = null
  dialogVisible.value = true
}

function openEdit(row: SysUser): void {
  current.value = row
  dialogVisible.value = true
}

async function handleDelete(row: SysUser): Promise<void> {
  await ElMessageBox.confirm(`确认删除用户 ${row.username}？`, '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  loadData()
}

async function handleBatchDelete(): Promise<void> {
  await ElMessageBox.confirm(`确认删除选中的 ${selectedIds.value.length} 个用户？`, '提示', {
    type: 'warning',
  })
  await batchDeleteUsers(selectedIds.value)
  ElMessage.success('批量删除成功')
  loadData()
}

onMounted(async () => {
  roles.value = await fetchRolesAll().catch(() => [])
  depts.value = await fetchDepts().catch(() => [])
  loadData()
})
</script>
