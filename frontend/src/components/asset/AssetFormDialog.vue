<template>
  <el-dialog
    :model-value="visible"
    :title="form.id ? '编辑资产' : '新增资产'"
    width="720px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="100px"
      class="dialog-form"
    >
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="资产编号" prop="assetCode">
            <el-input v-model="form.assetCode" placeholder="全局唯一编号" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="资产名称" prop="assetName">
            <el-input v-model="form.assetName" placeholder="资产名称" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="资产类别" prop="categoryId">
            <el-tree-select
              v-model="form.categoryId"
              :data="categories"
              :props="{ label: 'categoryName', value: 'id', children: 'children' }"
              check-strictly
              clearable
              placeholder="选择类别"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态" prop="status">
            <el-select v-model="form.status" style="width: 100%">
              <el-option
                v-for="(label, value) in ASSET_STATUS_MAP"
                :key="value"
                :label="label"
                :value="value"
              />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="品牌" prop="brand">
            <el-input v-model="form.brand" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="型号" prop="model">
            <el-input v-model="form.model" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="购置日期" prop="purchaseDate">
            <el-date-picker
              v-model="form.purchaseDate"
              type="date"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="原值" prop="purchasePrice">
            <el-input-number
              v-model="form.purchasePrice"
              :min="0"
              :precision="2"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="供应商" prop="supplier">
            <el-input v-model="form.supplier" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="序列号" prop="snCode">
            <el-input v-model="form.snCode" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="条码" prop="barcode">
            <el-input v-model="form.barcode" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="RFID" prop="rfidCode">
            <el-input v-model="form.rfidCode" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="位置" prop="locationId">
            <el-tree-select
              v-model="form.locationId"
              :data="locations"
              :props="{ label: 'locationName', value: 'id', children: 'children' }"
              check-strictly
              clearable
              placeholder="选择位置"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="使用年限(月)" prop="usefulLifeMonths">
            <el-input-number v-model="form.usefulLifeMonths" :min="1" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="残值率" prop="residualRate">
            <el-input-number
              v-model="form.residualRate"
              :min="0"
              :max="1"
              :step="0.01"
              :precision="4"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="启用日期" prop="startUseDate">
            <el-date-picker
              v-model="form.startUseDate"
              type="date"
              value-format="YYYY-MM-DD"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="图片地址" prop="imageUrl">
            <el-input v-model="form.imageUrl" placeholder="图片 URL 或上传后回填" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注" prop="remark">
            <el-input v-model="form.remark" type="textarea" :rows="2" />
          </el-form-item>
        </el-col>
      </el-row>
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
import { createAsset, updateAsset } from '@/api/asset'
import type { Asset, AssetCategory, AssetForm } from '@/types/asset'
import type { LocationNode } from '@/types/location'
import { ASSET_STATUS_MAP } from '@/types/common'

const props = defineProps<{
  visible: boolean
  data?: Asset | null
  categories: AssetCategory[]
  locations: LocationNode[]
}>()

const emit = defineEmits<{
  'update:visible': [value: boolean]
  success: []
}>()

const formRef = ref<FormInstance>()
const saving = ref(false)

function emptyForm(): AssetForm {
  return {
    assetCode: '',
    assetName: '',
    categoryId: undefined,
    brand: '',
    model: '',
    imageUrl: '',
    purchaseDate: '',
    purchasePrice: undefined,
    supplier: '',
    snCode: '',
    barcode: '',
    rfidCode: '',
    locationId: undefined,
    userId: undefined,
    deptId: undefined,
    status: 'idle',
    depreciationMethod: 'straight_line',
    usefulLifeMonths: 60,
    residualRate: 0.05,
    startUseDate: '',
    remark: '',
  }
}

const form = reactive<AssetForm>(emptyForm())

const rules: FormRules<AssetForm> = {
  assetCode: [{ required: true, message: '请输入资产编号', trigger: 'blur' }],
  assetName: [{ required: true, message: '请输入资产名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择类别', trigger: 'change' }],
  purchasePrice: [{ required: true, message: '请输入原值', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  usefulLifeMonths: [{ required: true, message: '请输入使用年限', trigger: 'blur' }],
  residualRate: [{ required: true, message: '请输入残值率', trigger: 'blur' }],
}

watch(
  () => props.visible,
  (v) => {
    if (!v) return
    Object.assign(form, emptyForm())
    if (props.data) {
      Object.assign(form, {
        id: props.data.id,
        assetCode: props.data.assetCode,
        assetName: props.data.assetName,
        categoryId: props.data.categoryId,
        brand: props.data.brand,
        model: props.data.model,
        imageUrl: props.data.imageUrl,
        purchaseDate: props.data.purchaseDate,
        purchasePrice: props.data.purchasePrice,
        supplier: props.data.supplier,
        snCode: props.data.snCode,
        barcode: props.data.barcode,
        rfidCode: props.data.rfidCode,
        locationId: props.data.locationId,
        userId: props.data.userId,
        deptId: props.data.deptId,
        status: props.data.status,
        depreciationMethod: props.data.depreciationMethod || 'straight_line',
        usefulLifeMonths: props.data.usefulLifeMonths || 60,
        residualRate: props.data.residualRate ?? 0.05,
        startUseDate: props.data.startUseDate,
        remark: props.data.remark,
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
      await updateAsset(form.id, form)
    } else {
      await createAsset(form)
    }
    ElMessage.success('保存成功')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
