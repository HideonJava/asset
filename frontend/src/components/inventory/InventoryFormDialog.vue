<template>
  <el-dialog
    :model-value="visible"
    :title="form.id ? '编辑盘点任务' : '新建盘点任务'"
    width="520px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="任务标题" prop="title">
        <el-input v-model="form.title" />
      </el-form-item>
      <el-form-item label="盘点范围" prop="scopeType">
        <el-radio-group v-model="form.scopeType">
          <el-radio value="location">按位置</el-radio>
          <el-radio value="category">按类别</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="范围对象" prop="scopeId">
        <el-tree-select
          v-if="form.scopeType === 'location'"
          v-model="form.scopeId"
          :data="locations"
          :props="{ label: 'locationName', value: 'id', children: 'children' }"
          check-strictly
          clearable
          style="width: 100%"
        />
        <el-tree-select
          v-else
          v-model="form.scopeId"
          :data="categories"
          :props="{ label: 'categoryName', value: 'id', children: 'children' }"
          check-strictly
          clearable
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="2" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSubmit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { createInventory, updateInventory } from '@/api/inventory'
import type { InventoryForm, InventoryTask } from '@/types/inventory'
import type { AssetCategory } from '@/types/asset'
import type { LocationNode } from '@/types/location'

const props = defineProps<{
  visible: boolean
  data?: InventoryTask | null
  locations: LocationNode[]
  categories: AssetCategory[]
}>()

const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<InventoryForm>({
  title: '',
  scopeType: 'location',
  scopeId: undefined,
  remark: '',
})

const rules: FormRules<InventoryForm> = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  scopeType: [{ required: true, message: '请选择范围类型', trigger: 'change' }],
  scopeId: [{ required: true, message: '请选择范围对象', trigger: 'change' }],
}

watch(
  () => props.visible,
  (v) => {
    if (!v) return
    if (props.data) {
      Object.assign(form, {
        id: props.data.id,
        title: props.data.title,
        scopeType: props.data.scopeType,
        scopeId: props.data.scopeId,
        remark: props.data.remark || '',
      })
    } else {
      Object.assign(form, {
        id: undefined,
        title: '',
        scopeType: 'location',
        scopeId: undefined,
        remark: '',
      })
    }
  },
)

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (form.id) await updateInventory(form.id, form)
    else await createInventory(form)
    ElMessage.success('保存成功')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
