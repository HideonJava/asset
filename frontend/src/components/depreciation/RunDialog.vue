<template>
  <el-dialog
    :model-value="visible"
    title="批量计提折旧"
    width="420px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="会计期间" prop="period">
        <el-date-picker
          v-model="form.period"
          type="month"
          value-format="YYYY-MM"
          placeholder="选择年月"
          style="width: 100%"
        />
      </el-form-item>
      <el-alert
        title="仅对「在用/闲置」且未报废资产按直线法计提"
        type="info"
        :closable="false"
        show-icon
      />
    </el-form>
    <template #footer>
      <el-button @click="emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSubmit">开始计提</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'
import { runDepreciation } from '@/api/depreciation'
import type { DepreciationRunForm } from '@/types/depreciation'

defineProps<{ visible: boolean }>()
const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<DepreciationRunForm>({
  period: dayjs().format('YYYY-MM'),
})

const rules: FormRules<DepreciationRunForm> = {
  period: [{ required: true, message: '请选择期间', trigger: 'change' }],
}

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const res = await runDepreciation({ ...form })
    ElMessage.success(`计提完成，共处理 ${res.count ?? 0} 条`)
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
