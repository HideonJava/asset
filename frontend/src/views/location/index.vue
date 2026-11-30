<template>
  <div class="location-page">
    <el-row :gutter="16">
      <el-col :span="8">
        <div class="page-card tree-card">
          <div class="table-toolbar">
            <span class="card-title">位置树</span>
            <el-button type="primary" size="small" @click="openCreate(null)">新增顶级</el-button>
          </div>
          <el-input v-model="filterText" placeholder="搜索位置" clearable class="mb-12" />
          <el-tree
            ref="treeRef"
            v-loading="loading"
            :data="treeData"
            :props="{ label: 'locationName', children: 'children' }"
            node-key="id"
            highlight-current
            default-expand-all
            :filter-node-method="filterNode"
            @node-click="onNodeClick"
          >
            <template #default="{ data }">
              <span class="tree-node">
                <span>{{ data.locationName }}</span>
                <el-tag size="small" type="info">{{ locationTypeLabel(data.locationType) }}</el-tag>
              </span>
            </template>
          </el-tree>
        </div>
      </el-col>
      <el-col :span="16">
        <div class="page-card">
          <div class="table-toolbar">
            <span class="card-title">位置详情</span>
            <div>
              <el-button
                type="primary"
                :disabled="!current"
                @click="openCreate(current?.id ?? null)"
              >
                新增子节点
              </el-button>
              <el-button :disabled="!current" @click="openEdit">编辑</el-button>
              <el-button type="danger" :disabled="!current" @click="handleDelete">删除</el-button>
            </div>
          </div>
          <el-descriptions v-if="current" :column="2" border>
            <el-descriptions-item label="编码">{{ current.locationCode }}</el-descriptions-item>
            <el-descriptions-item label="名称">{{ current.locationName }}</el-descriptions-item>
            <el-descriptions-item label="类型">
              {{ locationTypeLabel(current.locationType) }}
            </el-descriptions-item>
            <el-descriptions-item label="排序">{{ current.sort }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="current.status === 1 ? 'success' : 'info'" size="small">
                {{ current.status === 1 ? '启用' : '停用' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="ID">{{ current.id }}</el-descriptions-item>
          </el-descriptions>
          <el-empty v-else description="请选择左侧位置节点" />
        </div>
      </el-col>
    </el-row>

    <LocationFormDialog
      v-model:visible="dialogVisible"
      :data="editData"
      :parent-id="parentId"
      :tree-data="treeData"
      @success="loadTree"
    />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import type { ElTree } from 'element-plus'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteLocation, fetchLocationTree } from '@/api/location'
import LocationFormDialog from '@/components/location/LocationFormDialog.vue'
import type { LocationNode } from '@/types/location'
import { locationTypeLabel } from '@/utils/format'

const loading = ref(false)
const treeData = ref<LocationNode[]>([])
const current = ref<LocationNode | null>(null)
const filterText = ref('')
const treeRef = ref<InstanceType<typeof ElTree>>()
const dialogVisible = ref(false)
const editData = ref<LocationNode | null>(null)
const parentId = ref<number | null>(null)

watch(filterText, (val) => {
  treeRef.value?.filter(val)
})

function filterNode(value: string, data: LocationNode): boolean {
  if (!value) return true
  return data.locationName.includes(value) || data.locationCode.includes(value)
}

async function loadTree(): Promise<void> {
  loading.value = true
  try {
    treeData.value = await fetchLocationTree()
  } finally {
    loading.value = false
  }
}

function onNodeClick(node: LocationNode): void {
  current.value = node
}

function openCreate(pid: number | null): void {
  editData.value = null
  parentId.value = pid
  dialogVisible.value = true
}

function openEdit(): void {
  if (!current.value) return
  editData.value = current.value
  parentId.value = current.value.parentId
  dialogVisible.value = true
}

async function handleDelete(): Promise<void> {
  if (!current.value) return
  await ElMessageBox.confirm(`确认删除位置「${current.value.locationName}」？`, '提示', {
    type: 'warning',
  })
  await deleteLocation(current.value.id)
  ElMessage.success('删除成功')
  current.value = null
  loadTree()
}

onMounted(loadTree)
</script>

<style scoped lang="scss">
.card-title {
  font-weight: 600;
}

.mb-12 {
  margin-bottom: 12px;
}

.tree-card {
  min-height: 560px;
}

.tree-node {
  display: flex;
  align-items: center;
  gap: 8px;
  flex: 1;
}
</style>
