<template>
  <el-dialog
    :model-value="visible"
    :title="form.id ? '编辑位置' : '新增位置'"
    width="520px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="上级位置" prop="parentId">
        <el-tree-select
          v-model="form.parentId"
          :data="treeData"
          :props="{ label: 'locationName', value: 'id', children: 'children' }"
          check-strictly
          clearable
          placeholder="无（顶级）"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="位置编码" prop="locationCode">
        <el-input v-model="form.locationCode" />
      </el-form-item>
      <el-form-item label="位置名称" prop="locationName">
        <el-input v-model="form.locationName" />
      </el-form-item>
      <el-form-item label="类型" prop="locationType">
        <el-select v-model="form.locationType" style="width: 100%">
          <el-option
            v-for="(label, value) in LOCATION_TYPE_MAP"
            :key="value"
            :label="label"
            :value="value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="form.sort" :min="0" style="width: 100%" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSubmit">确定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { createLocation, updateLocation } from '@/api/location'
import type { LocationForm, LocationNode } from '@/types/location'
import { LOCATION_TYPE_MAP } from '@/types/common'

const props = defineProps<{
  visible: boolean
  data?: LocationNode | null
  parentId?: number | null
  treeData: LocationNode[]
}>()

const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<LocationForm>({
  parentId: null,
  locationCode: '',
  locationName: '',
  locationType: 'building',
  sort: 0,
  status: 1,
})

const rules: FormRules<LocationForm> = {
  locationCode: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  locationName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  locationType: [{ required: true, message: '请选择类型', trigger: 'change' }],
}

watch(
  () => props.visible,
  (v) => {
    if (!v) return
    if (props.data) {
      Object.assign(form, {
        id: props.data.id,
        parentId: props.data.parentId,
        locationCode: props.data.locationCode,
        locationName: props.data.locationName,
        locationType: props.data.locationType,
        sort: props.data.sort,
        status: props.data.status,
      })
    } else {
      Object.assign(form, {
        id: undefined,
        parentId: props.parentId ?? null,
        locationCode: '',
        locationName: '',
        locationType: 'building',
        sort: 0,
        status: 1,
      })
    }
  },
)

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (form.id) {
      await updateLocation(form.id, form)
    } else {
      await createLocation(form)
    }
    ElMessage.success('保存成功')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
