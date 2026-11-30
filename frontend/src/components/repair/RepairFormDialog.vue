<template>
  <el-dialog
    :model-value="visible"
    :title="form.id ? '编辑报修单' : '新建报修单'"
    width="520px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="资产ID" prop="assetId">
        <el-input-number v-model="form.assetId" :min="1" style="width: 100%" />
      </el-form-item>
      <el-form-item label="故障描述" prop="faultDesc">
        <el-input v-model="form.faultDesc" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="指派给" prop="assignee">
        <el-input v-model="form.assignee" />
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
import { createRepair, updateRepair } from '@/api/workflow'
import type { RepairForm, RepairOrder } from '@/types/workflow'

const props = defineProps<{ visible: boolean; data?: RepairOrder | null }>()
const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<RepairForm>({
  assetId: undefined,
  faultDesc: '',
  assignee: '',
  remark: '',
})

const rules: FormRules<RepairForm> = {
  assetId: [{ required: true, message: '请输入资产ID', trigger: 'blur' }],
  faultDesc: [{ required: true, message: '请填写故障描述', trigger: 'blur' }],
}

watch(
  () => props.visible,
  (v) => {
    if (!v) return
    if (props.data) {
      Object.assign(form, {
        id: props.data.id,
        assetId: props.data.assetId,
        faultDesc: props.data.faultDesc,
        assignee: props.data.assignee || '',
        remark: '',
      })
    } else {
      Object.assign(form, {
        id: undefined,
        assetId: undefined,
        faultDesc: '',
        assignee: '',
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
    if (form.id) await updateRepair(form.id, form)
    else await createRepair(form)
    ElMessage.success('保存成功')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
