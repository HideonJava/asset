<template>
  <el-dialog
    :model-value="visible"
    :title="form.id ? '编辑调拨单' : '新调拨单'"
    width="640px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item label="调入位置" prop="toLocationId">
        <el-tree-select
          v-model="form.toLocationId"
          :data="locations"
          :props="{ label: 'locationName', value: 'id', children: 'children' }"
          check-strictly
          clearable
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="调出位置" prop="fromLocationId">
        <el-tree-select
          v-model="form.fromLocationId"
          :data="locations"
          :props="{ label: 'locationName', value: 'id', children: 'children' }"
          check-strictly
          clearable
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="资产ID列表" prop="assetIds">
        <el-select
          v-model="form.assetIds"
          multiple
          filterable
          allow-create
          default-first-option
          placeholder="输入资产ID回车添加"
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="调拨原因" prop="reason">
        <el-input v-model="form.reason" type="textarea" :rows="3" />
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
import { createTransfer, updateTransfer } from '@/api/transfer'
import type { Transfer, TransferForm } from '@/types/transfer'
import type { LocationNode } from '@/types/location'

const props = defineProps<{
  visible: boolean
  data?: Transfer | null
  locations: LocationNode[]
}>()

const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<TransferForm>({
  toLocationId: undefined,
  fromLocationId: undefined,
  reason: '',
  assetIds: [],
})

const rules: FormRules<TransferForm> = {
  toLocationId: [{ required: true, message: '请选择调入位置', trigger: 'change' }],
  assetIds: [{ required: true, type: 'array', min: 1, message: '请至少选择一个资产', trigger: 'change' }],
  reason: [{ required: true, message: '请填写调拨原因', trigger: 'blur' }],
}

watch(
  () => props.visible,
  (v) => {
    if (!v) return
    if (props.data) {
      Object.assign(form, {
        id: props.data.id,
        toLocationId: props.data.toLocationId,
        fromLocationId: props.data.fromLocationId,
        reason: props.data.reason || '',
        assetIds: (props.data.items || []).map((i) => i.assetId),
      })
    } else {
      Object.assign(form, {
        id: undefined,
        toLocationId: undefined,
        fromLocationId: undefined,
        reason: '',
        assetIds: [],
      })
    }
  },
)

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  const payload: TransferForm = {
    ...form,
    assetIds: form.assetIds.map((id) => Number(id)),
  }
  saving.value = true
  try {
    if (form.id) {
      await updateTransfer(form.id, payload)
    } else {
      await createTransfer(payload)
    }
    ElMessage.success('保存成功')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
