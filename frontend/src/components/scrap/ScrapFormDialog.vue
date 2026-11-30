<template>
  <el-dialog
    :model-value="visible"
    :title="form.id ? '编辑报废单' : '新建报废单'"
    width="520px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="资产ID" prop="assetId">
        <el-input-number v-model="form.assetId" :min="1" style="width: 100%" />
      </el-form-item>
      <el-form-item label="报废原因" prop="reason">
        <el-input v-model="form.reason" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="残值" prop="residualValue">
        <el-input-number
          v-model="form.residualValue"
          :min="0"
          :precision="2"
          style="width: 100%"
        />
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
import { createScrap, updateScrap } from '@/api/workflow'
import type { ScrapForm, ScrapOrder } from '@/types/workflow'

const props = defineProps<{ visible: boolean; data?: ScrapOrder | null }>()
const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<ScrapForm>({
  assetId: undefined,
  reason: '',
  residualValue: 0,
})

const rules: FormRules<ScrapForm> = {
  assetId: [{ required: true, message: '请输入资产ID', trigger: 'blur' }],
  reason: [{ required: true, message: '请填写报废原因', trigger: 'blur' }],
}

watch(
  () => props.visible,
  (v) => {
    if (!v) return
    if (props.data) {
      Object.assign(form, {
        id: props.data.id,
        assetId: props.data.assetId,
        reason: props.data.reason,
        residualValue: props.data.residualValue ?? 0,
      })
    } else {
      Object.assign(form, {
        id: undefined,
        assetId: undefined,
        reason: '',
        residualValue: 0,
      })
    }
  },
)

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (form.id) await updateScrap(form.id, form)
    else await createScrap(form)
    ElMessage.success('保存成功')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
