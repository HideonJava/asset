<template>
  <el-dialog
    :model-value="visible"
    title="创建批量编码"
    width="520px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="dialog-form">
      <el-form-item label="前缀" prop="prefix">
        <el-input v-model="form.prefix" placeholder="如 ASSET-" />
      </el-form-item>
      <el-form-item label="起始号" prop="startNo">
        <el-input-number v-model="form.startNo" :min="1" style="width: 100%" />
      </el-form-item>
      <el-form-item label="数量" prop="quantity">
        <el-input-number v-model="form.quantity" :min="1" :max="5000" style="width: 100%" />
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
      <el-form-item label="打印模板" prop="printTemplate">
        <el-input v-model="form.printTemplate" placeholder="可选模板标识" />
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
import { createCodeBatch } from '@/api/code'
import type { CodeBatchForm } from '@/types/code'
import { CODE_TYPE_MAP } from '@/types/common'

defineProps<{ visible: boolean }>()
const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<CodeBatchForm>({
  prefix: 'ASSET-',
  startNo: 1,
  quantity: 100,
  codeType: 'qrcode',
  printTemplate: '',
})

const rules: FormRules<CodeBatchForm> = {
  prefix: [{ required: true, message: '请输入前缀', trigger: 'blur' }],
  startNo: [{ required: true, message: '请输入起始号', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入数量', trigger: 'blur' }],
  codeType: [{ required: true, message: '请选择类型', trigger: 'change' }],
}

watch(
  () => form,
  () => undefined,
)

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await createCodeBatch({ ...form })
    ElMessage.success('批量任务已创建')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
