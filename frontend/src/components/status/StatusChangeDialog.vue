<template>
  <el-dialog
    :model-value="visible"
    title="变更资产状态"
    width="480px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="目标状态" prop="status">
        <el-select v-model="form.status" style="width: 100%">
          <el-option
            v-for="(label, value) in ASSET_STATUS_MAP"
            :key="value"
            :label="label"
            :value="value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="备注" prop="remark">
        <el-input v-model="form.remark" type="textarea" :rows="3" />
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
import { updateBizAssetStatus } from '@/api/asset'
import type { AssetStatusUpdate } from '@/types/asset'
import { ASSET_STATUS_MAP, type AssetStatus } from '@/types/common'

const props = defineProps<{
  visible: boolean
  assetId: number
  currentStatus?: AssetStatus
}>()

const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<AssetStatusUpdate>({ status: 'idle', remark: '' })

const rules: FormRules<AssetStatusUpdate> = {
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}

watch(
  () => props.visible,
  (v) => {
    if (v) {
      form.status = props.currentStatus || 'idle'
      form.remark = ''
    }
  },
)

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await updateBizAssetStatus(props.assetId, { ...form })
    ElMessage.success('状态已更新')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
