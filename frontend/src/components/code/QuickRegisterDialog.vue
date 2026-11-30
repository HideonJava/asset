<template>
  <el-dialog
    :model-value="visible"
    title="扫码快速登记"
    width="560px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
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
        <el-input v-model="form.codeValue" placeholder="扫码枪录入" />
      </el-form-item>
      <el-form-item label="资产名称" prop="assetName">
        <el-input v-model="form.assetName" />
      </el-form-item>
      <el-form-item label="类别" prop="categoryId">
        <el-tree-select
          v-model="form.categoryId"
          :data="categories"
          :props="{ label: 'categoryName', value: 'id', children: 'children' }"
          check-strictly
          clearable
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="原值" prop="purchasePrice">
        <el-input-number v-model="form.purchasePrice" :min="0" :precision="2" style="width: 100%" />
      </el-form-item>
      <el-form-item label="位置" prop="locationId">
        <el-tree-select
          v-model="form.locationId"
          :data="locations"
          :props="{ label: 'locationName', value: 'id', children: 'children' }"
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
      <el-button type="primary" :loading="saving" @click="handleSubmit">登记</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { quickRegister } from '@/api/code'
import type { QuickRegisterForm } from '@/types/code'
import type { AssetCategory } from '@/types/asset'
import type { LocationNode } from '@/types/location'
import { CODE_TYPE_MAP } from '@/types/common'

defineProps<{
  visible: boolean
  categories: AssetCategory[]
  locations: LocationNode[]
}>()

const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<QuickRegisterForm>({
  codeType: 'qrcode',
  codeValue: '',
  assetName: '',
  categoryId: undefined,
  purchasePrice: undefined,
  locationId: undefined,
  remark: '',
})

const rules: FormRules<QuickRegisterForm> = {
  codeType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  codeValue: [{ required: true, message: '请输入编码', trigger: 'blur' }],
  assetName: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择类别', trigger: 'change' }],
}

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await quickRegister({ ...form })
    ElMessage.success('快速登记成功')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
