<template>
  <el-dialog
    :model-value="visible"
    title="绑定条码/RFID"
    width="480px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="资产ID" prop="assetId">
        <el-input-number v-model="form.assetId" :min="1" style="width: 100%" />
      </el-form-item>
      <el-form-item label="编码类型" prop="codeType">
        <el-select v-model="form.codeType" style="width: 100%">
          <el-option
            v-for="(label, value) in CODE_TYPE_MAP"
            :key="value"
            :label="label"
            :value="value"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="编码值" prop="codeValue">
        <el-input v-model="form.codeValue" placeholder="扫码或手工录入" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="emit('update:visible', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSubmit">绑定</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { bindAssetCode } from '@/api/code'
import type { CodeBindForm } from '@/types/code'
import { CODE_TYPE_MAP } from '@/types/common'

defineProps<{ visible: boolean }>()
const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<CodeBindForm>({
  assetId: 0,
  codeType: 'barcode',
  codeValue: '',
})

const rules: FormRules<CodeBindForm> = {
  assetId: [{ required: true, message: '请输入资产ID', trigger: 'blur' }],
  codeType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  codeValue: [{ required: true, message: '请输入编码值', trigger: 'blur' }],
}

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await bindAssetCode({ ...form })
    ElMessage.success('绑定成功')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
