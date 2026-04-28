<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-800">用户管理</h1>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新增用户
      </el-button>
    </div>
    
    <el-card class="shadow-sm">
      <template #header>
        <div class="flex items-center justify-between">
          <span class="text-gray-700 font-medium">用户列表</span>
          <div class="flex gap-2">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索用户名/姓名"
              clearable
              style="width: 200px"
              @clear="loadUsers"
              @keyup.enter="loadUsers"
            >
              <template #append>
                <el-button :icon="Search" @click="loadUsers" />
              </template>
            </el-input>
            <el-select
              v-model="searchRole"
              placeholder="角色筛选"
              clearable
              style="width: 120px"
              @change="loadUsers"
            >
              <el-option label="管理员" value="ROLE_ADMIN" />
              <el-option label="审批人" value="ROLE_APPROVER" />
              <el-option label="普通用户" value="ROLE_USER" />
            </el-select>
          </div>
        </div>
      </template>
      
      <el-table :data="displayUsers" style="width: 100%" v-loading="loading">
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="realName" label="姓名" width="120" />
        <el-table-column prop="email" label="邮箱" width="200" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="departmentName" label="部门" width="150">
          <template #default="{ row }">
            {{ row.department?.name || row.departmentName || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="roles" label="角色" width="180">
          <template #default="{ row }">
            <el-tag
              v-for="role in row.roles"
              :key="role"
              :type="getRoleTagType(role)"
              size="small"
              class="mr-1"
            >
              {{ getRoleText(role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isActive" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isActive ? 'success' : 'danger'">
              {{ row.isActive ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleResetPassword(row)">重置密码</el-button>
            <el-button
              :type="row.isActive ? 'danger' : 'success'"
              link
              @click="handleToggleStatus(row)"
            >
              {{ row.isActive ? '禁用' : '启用' }}
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="mt-4 flex justify-end">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadUsers"
          @current-change="loadUsers"
        />
      </div>
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑用户' : '新增用户'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" :disabled="isEdit" />
        </el-form-item>
        
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input
            v-model="userForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword" v-if="!isEdit">
          <el-input
            v-model="userForm.confirmPassword"
            type="password"
            placeholder="请确认密码"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="userForm.realName" placeholder="请输入姓名" />
        </el-form-item>
        
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
        
        <el-form-item label="部门" prop="departmentId">
          <el-tree-select
            v-model="userForm.departmentId"
            :data="departmentTree"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择部门"
            clearable
            check-strictly
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="角色" prop="roles">
          <el-checkbox-group v-model="userForm.roles">
            <el-checkbox label="ROLE_ADMIN">管理员</el-checkbox>
            <el-checkbox label="ROLE_APPROVER">审批人</el-checkbox>
            <el-checkbox label="ROLE_USER">普通用户</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import type { User, Department, ApiResponse } from '@/types'
import { userApi } from '@/api/user'
import { departmentApi } from '@/api/department'
import dayjs from 'dayjs'

const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const searchKeyword = ref('')
const searchRole = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const userFormRef = ref<FormInstance>()

const users = ref<User[]>([])
const departmentTree = ref<Department[]>([])

const userForm = reactive({
  id: null as number | null,
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  email: '',
  phone: '',
  departmentId: null as number | null,
  roles: [] as string[]
})

const validateConfirmPassword = (_rule: any, value: string, callback: any) => {
  if (value !== userForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const userRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度必须在 3-50 个字符之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 100, message: '密码长度必须在 6-100 个字符之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  roles: [
    { required: true, type: 'array', min: 1, message: '请至少选择一个角色', trigger: 'change' }
  ]
}

const displayUsers = computed(() => {
  let result = users.value
  
  if (searchKeyword.value) {
    result = result.filter(u => 
      u.username?.includes(searchKeyword.value) ||
      u.realName?.includes(searchKeyword.value)
    )
  }
  
  if (searchRole.value) {
    result = result.filter(u => u.roles.includes(searchRole.value))
  }
  
  return result
})

const formatDate = (date: string) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const getRoleTagType = (role: string): string => {
  const map: Record<string, string> = {
    ROLE_ADMIN: 'danger',
    ROLE_APPROVER: 'warning',
    ROLE_USER: 'info'
  }
  return map[role] || 'info'
}

const getRoleText = (role: string): string => {
  const map: Record<string, string> = {
    ROLE_ADMIN: '管理员',
    ROLE_APPROVER: '审批人',
    ROLE_USER: '普通用户'
  }
  return map[role] || role
}

const handleApiError = (response: ApiResponse<any>): boolean => {
  if (!response.success) {
    ElMessage.error(response.message || '操作失败')
    return false
  }
  return true
}

const loadUsers = async () => {
  loading.value = true
  try {
    const result = await userApi.getList({
      keyword: searchKeyword.value || undefined,
      role: searchRole.value || undefined
    })
    
    if (handleApiError(result) && result.data) {
      users.value = result.data
      total.value = result.data.length
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const loadDepartments = async () => {
  try {
    const result = await departmentApi.getTree()
    if (handleApiError(result) && result.data) {
      departmentTree.value = result.data
    }
  } catch (error) {
    console.error('加载部门树失败:', error)
  }
}

const handleCreate = () => {
  isEdit.value = false
  resetForm()
  userForm.roles = ['ROLE_USER']
  dialogVisible.value = true
}

const handleEdit = (row: User) => {
  isEdit.value = true
  resetForm()
  
  userForm.id = row.id
  userForm.username = row.username || ''
  userForm.realName = row.realName || ''
  userForm.email = row.email || ''
  userForm.phone = row.phone || ''
  userForm.departmentId = row.departmentId || null
  userForm.roles = [...(row.roles || [])]
  
  dialogVisible.value = true
}

const handleResetPassword = async (row: User) => {
  try {
    await ElMessageBox.confirm(
      `确定要重置用户 "${row.username}" 的密码吗？\n重置后密码为：123456`,
      '重置密码',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const result = await userApi.resetPassword(row.id!)
    if (handleApiError(result)) {
      ElMessage.success('密码重置成功')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('重置密码失败:', error)
    }
  }
}

const handleToggleStatus = async (row: User) => {
  const action = row.isActive ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}用户 "${row.username}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    let result
    if (row.isActive) {
      result = await userApi.disable(row.id!)
    } else {
      result = await userApi.enable(row.id!)
    }
    
    if (handleApiError(result)) {
      row.isActive = !row.isActive
      ElMessage.success(`${action}成功`)
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const handleDelete = async (row: User) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户 "${row.username}" 吗？删除后无法恢复。`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const result = await userApi.delete(row.id!)
    if (handleApiError(result)) {
      const index = users.value.findIndex(u => u.id === row.id)
      if (index > -1) {
        users.value.splice(index, 1)
        total.value--
      }
      ElMessage.success('删除成功')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const handleSubmit = async () => {
  if (!userFormRef.value) return
  
  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (isEdit.value) {
          const result = await userApi.update(userForm.id!, {
            realName: userForm.realName,
            email: userForm.email,
            phone: userForm.phone,
            departmentId: userForm.departmentId || undefined,
            roles: userForm.roles
          })
          
          if (handleApiError(result)) {
            const index = users.value.findIndex(u => u.id === userForm.id)
            if (index > -1) {
              users.value[index] = {
                ...users.value[index],
                realName: userForm.realName,
                email: userForm.email,
                phone: userForm.phone,
                departmentId: userForm.departmentId || undefined,
                roles: userForm.roles
              }
            }
            ElMessage.success('更新成功')
            dialogVisible.value = false
          }
        } else {
          const result = await userApi.create({
            username: userForm.username,
            password: userForm.password,
            realName: userForm.realName,
            email: userForm.email,
            phone: userForm.phone,
            departmentId: userForm.departmentId || undefined,
            roles: userForm.roles
          })
          
          if (handleApiError(result) && result.data) {
            users.value.unshift(result.data)
            total.value++
            ElMessage.success('创建成功')
            dialogVisible.value = false
          }
        }
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败')
      } finally {
        submitting.value = false
      }
    }
  })
}

const resetForm = () => {
  userForm.id = null
  userForm.username = ''
  userForm.password = ''
  userForm.confirmPassword = ''
  userForm.realName = ''
  userForm.email = ''
  userForm.phone = ''
  userForm.departmentId = null
  userForm.roles = []
  
  userFormRef.value?.resetFields()
}

onMounted(() => {
  loadUsers()
  loadDepartments()
})
</script>
