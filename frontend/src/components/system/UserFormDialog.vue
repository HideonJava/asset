<template>
  <el-dialog
    :model-value="visible"
    :title="form.id ? '编辑用户' : '新增用户'"
    width="560px"
    destroy-on-close
    @close="emit('update:visible', false)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" :disabled="!!form.id" />
      </el-form-item>
      <el-form-item v-if="!form.id" label="密码" prop="password">
        <el-input v-model="form.password" type="password" show-password />
      </el-form-item>
      <el-form-item label="姓名" prop="realName">
        <el-input v-model="form.realName" />
      </el-form-item>
      <el-form-item label="手机" prop="phone">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" />
      </el-form-item>
      <el-form-item label="部门" prop="deptId">
        <el-tree-select
          v-model="form.deptId"
          :data="depts"
          :props="{ label: 'deptName', value: 'id', children: 'children' }"
          check-strictly
          clearable
          style="width: 100%"
        />
      </el-form-item>
      <el-form-item label="角色" prop="roleIds">
        <el-select v-model="form.roleIds" multiple style="width: 100%">
          <el-option
            v-for="role in roles"
            :key="role.id"
            :label="role.roleName"
            :value="role.id"
          />
        </el-select>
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
import { computed, reactive, ref, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage } from 'element-plus'
import { createUser, updateUser } from '@/api/system'
import type { SysDept, SysRole, SysUser, UserForm } from '@/types/system'

const props = defineProps<{
  visible: boolean
  data?: SysUser | null
  roles: SysRole[]
  depts: SysDept[]
}>()

const emit = defineEmits<{ 'update:visible': [boolean]; success: [] }>()

const formRef = ref<FormInstance>()
const saving = ref(false)
const form = reactive<UserForm>({
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  deptId: undefined,
  status: 1,
  roleIds: [],
})

const rules = computed<FormRules<UserForm>>(() => ({
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: form.id
    ? []
    : [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  roleIds: [{ required: true, type: 'array', min: 1, message: '请选择角色', trigger: 'change' }],
}))

watch(
  () => props.visible,
  (v) => {
    if (!v) return
    if (props.data) {
      Object.assign(form, {
        id: props.data.id,
        username: props.data.username,
        password: '',
        realName: props.data.realName,
        phone: props.data.phone || '',
        email: props.data.email || '',
        deptId: props.data.deptId,
        status: props.data.status,
        roleIds: props.data.roleIds || [],
      })
    } else {
      Object.assign(form, {
        id: undefined,
        username: '',
        password: '',
        realName: '',
        phone: '',
        email: '',
        deptId: undefined,
        status: 1,
        roleIds: [],
      })
    }
  },
)

async function handleSubmit(): Promise<void> {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (form.id) await updateUser(form.id, form)
    else await createUser(form)
    ElMessage.success('保存成功')
    emit('update:visible', false)
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>
