<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-800">部门管理</h1>
      <el-button type="primary" @click="handleCreateRoot">
        <el-icon><Plus /></el-icon>
        新增根部门
      </el-button>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="shadow-sm h-full">
          <template #header>
            <span class="text-gray-700 font-medium">部门树</span>
          </template>
          
          <el-tree
            ref="treeRef"
            :data="departmentTree"
            :props="{ label: 'name', children: 'children' }"
            node-key="id"
            highlight-current
            :default-expand-all="true"
            @node-click="handleNodeClick"
            v-loading="loading"
          >
            <template #default="{ node, data }">
              <div class="flex items-center justify-between w-full pr-2">
                <span class="flex items-center">
                  <el-icon class="mr-2">
                    <component :is="data.children?.length ? 'OfficeBuilding' : 'Folder'" />
                  </el-icon>
                  {{ node.label }}
                  <el-tag v-if="!data.isActive" type="danger" size="small" class="ml-2">已禁用</el-tag>
                </span>
                <span class="flex gap-1">
                  <el-button
                    type="primary"
                    link
                    size="small"
                    @click.stop="handleAddChild(data)"
                    title="添加子部门"
                  >
                    <el-icon><Plus /></el-icon>
                  </el-button>
                  <el-button
                    type="primary"
                    link
                    size="small"
                    @click.stop="handleEdit(data)"
                    title="编辑"
                  >
                    <el-icon><Edit /></el-icon>
                  </el-button>
                  <el-button
                    type="danger"
                    link
                    size="small"
                    @click.stop="handleDelete(data)"
                    title="删除"
                  >
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </span>
              </div>
            </template>
          </el-tree>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card class="shadow-sm">
          <template #header v-if="selectedDept">
            <div class="flex items-center justify-between">
              <span class="text-gray-700 font-medium">部门详情</span>
              <div class="flex gap-2">
                <el-button type="primary" @click="handleEdit(selectedDept)">
                  <el-icon><Edit /></el-icon>
                  编辑
                </el-button>
                <el-button :type="selectedDept.isActive ? 'danger' : 'success'" @click="handleToggleStatus(selectedDept)">
                  {{ selectedDept.isActive ? '禁用' : '启用' }}
                </el-button>
              </div>
            </div>
          </template>
          
          <template #header v-else>
            <span class="text-gray-700 font-medium">部门详情</span>
          </template>
          
          <el-empty v-if="!selectedDept" description="请从左侧选择一个部门" />
          
          <template v-else>
            <el-descriptions :column="2" border>
              <el-descriptions-item label="部门名称">{{ selectedDept.name }}</el-descriptions-item>
              <el-descriptions-item label="部门编码">{{ selectedDept.code }}</el-descriptions-item>
              <el-descriptions-item label="上级部门">{{ selectedDept.parent?.name || selectedDept.parentName || '无（根部门）' }}</el-descriptions-item>
              <el-descriptions-item label="排序">{{ selectedDept.sortOrder }}</el-descriptions-item>
              <el-descriptions-item label="状态">
                <el-tag :type="selectedDept.isActive ? 'success' : 'danger'">
                  {{ selectedDept.isActive ? '正常' : '已禁用' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="创建时间">{{ formatDate(selectedDept.createdAt) }}</el-descriptions-item>
              <el-descriptions-item label="描述" :span="2">{{ selectedDept.description || '无' }}</el-descriptions-item>
            </el-descriptions>
            
            <el-divider content-position="left">子部门</el-divider>
            <el-table
              :data="selectedDept.children || []"
              style="width: 100%"
              v-if="selectedDept.children?.length"
            >
              <el-table-column prop="name" label="部门名称" />
              <el-table-column prop="code" label="部门编码" width="150" />
              <el-table-column prop="sortOrder" label="排序" width="100" />
              <el-table-column prop="isActive" label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.isActive ? 'success' : 'danger'" size="small">
                    {{ row.isActive ? '正常' : '已禁用' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="200" fixed="right">
                <template #default="{ row }">
                  <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
                  <el-button type="primary" link @click="handleAddChild(row)">添加子部门</el-button>
                  <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="暂无子部门" :image-size="60" />
            
            <el-divider content-position="left">部门人员</el-divider>
            <el-table :data="deptUsers" style="width: 100%" v-if="deptUsers.length" v-loading="loadingUsers">
              <el-table-column prop="username" label="用户名" width="150" />
              <el-table-column prop="realName" label="姓名" width="120" />
              <el-table-column prop="email" label="邮箱" />
              <el-table-column prop="phone" label="手机号" width="130" />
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
            </el-table>
            <el-empty v-else description="暂无人员" :image-size="60" />
          </template>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑部门' : '新增部门'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="deptFormRef"
        :model="deptForm"
        :rules="deptRules"
        label-width="100px"
      >
        <el-form-item label="部门名称" prop="name">
          <el-input v-model="deptForm.name" placeholder="请输入部门名称" />
        </el-form-item>
        
        <el-form-item label="部门编码" prop="code">
          <el-input v-model="deptForm.code" placeholder="请输入部门编码（英文）" :disabled="isEdit" />
        </el-form-item>
        
        <el-form-item label="上级部门" prop="parentId">
          <el-tree-select
            v-model="deptForm.parentId"
            :data="departmentTreeWithoutCurrent"
            :props="{ label: 'name', value: 'id', children: 'children' }"
            placeholder="请选择上级部门（不选则为根部门）"
            clearable
            check-strictly
            :disabled="!!currentEditDept?.children?.length"
            style="width: 100%"
          />
          <p v-if="currentEditDept?.children?.length" class="text-xs text-gray-500 mt-1">
            已有子部门，无法修改上级部门
          </p>
        </el-form-item>
        
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="deptForm.sortOrder" :min="0" style="width: 100%" />
          <span class="text-xs text-gray-500 ml-2">数字越小越靠前</span>
        </el-form-item>
        
        <el-form-item label="状态" prop="isActive" v-if="isEdit">
          <el-switch
            v-model="deptForm.isActive"
            active-text="正常"
            inactive-text="禁用"
          />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="deptForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入部门描述（可选）"
          />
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
import { ElMessage, ElMessageBox, ElTree } from 'element-plus'
import { Plus, Edit, Delete, OfficeBuilding, Folder } from '@element-plus/icons-vue'
import type { Department, User, ApiResponse } from '@/types'
import { departmentApi } from '@/api/department'
import { userApi } from '@/api/user'
import { cloneDeep } from 'lodash-es'
import dayjs from 'dayjs'

const treeRef = ref<InstanceType<typeof ElTree>>()
const deptFormRef = ref<FormInstance>()

const loading = ref(false)
const submitting = ref(false)
const loadingUsers = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const selectedDept = ref<Department | null>(null)
const currentEditDept = ref<Department | null>(null)

const departmentTree = ref<Department[]>([])
const deptUsers = ref<User[]>([])

const deptForm = reactive({
  id: null as number | null,
  name: '',
  code: '',
  parentId: null as number | null,
  sortOrder: 0,
  isActive: true,
  description: ''
})

const deptRules: FormRules = {
  name: [
    { required: true, message: '请输入部门名称', trigger: 'blur' },
    { min: 1, max: 100, message: '部门名称长度必须在 1-100 个字符之间', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入部门编码', trigger: 'blur' },
    { min: 1, max: 50, message: '部门编码长度必须在 1-50 个字符之间', trigger: 'blur' }
  ]
}

const departmentTreeWithoutCurrent = computed(() => {
  if (!currentEditDept.value || !currentEditDept.value.id) {
    return departmentTree.value
  }
  return filterTree(cloneDeep(departmentTree.value), currentEditDept.value.id)
})

const filterTree = (tree: Department[], excludeId: number): Department[] => {
  return tree
    .filter(item => item.id !== excludeId)
    .map(item => ({
      ...item,
      children: item.children ? filterTree(item.children, excludeId) : undefined
    }))
}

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

const loadDepartments = async () => {
  loading.value = true
  try {
    const result = await departmentApi.getTree()
    if (handleApiError(result) && result.data) {
      departmentTree.value = result.data
    }
  } catch (error) {
    console.error('加载部门树失败:', error)
    ElMessage.error('加载部门树失败')
  } finally {
    loading.value = false
  }
}

const loadDeptUsers = async (deptId: number) => {
  loadingUsers.value = true
  try {
    const result = await userApi.getByDepartment(deptId)
    if (handleApiError(result) && result.data) {
      deptUsers.value = result.data
    }
  } catch (error) {
    console.error('加载部门用户失败:', error)
    ElMessage.error('加载部门用户失败')
  } finally {
    loadingUsers.value = false
  }
}

const handleNodeClick = (data: Department) => {
  selectedDept.value = data
  loadDeptUsers(data.id!)
}

const resetForm = () => {
  deptForm.id = null
  deptForm.name = ''
  deptForm.code = ''
  deptForm.parentId = null
  deptForm.sortOrder = 0
  deptForm.isActive = true
  deptForm.description = ''
  
  currentEditDept.value = null
  deptFormRef.value?.resetFields()
}

const handleCreateRoot = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleAddChild = (parent: Department) => {
  isEdit.value = false
  resetForm()
  deptForm.parentId = parent.id
  dialogVisible.value = true
}

const handleEdit = (dept: Department) => {
  isEdit.value = true
  currentEditDept.value = dept
  resetForm()
  
  deptForm.id = dept.id
  deptForm.name = dept.name
  deptForm.code = dept.code
  deptForm.parentId = dept.parentId || null
  deptForm.sortOrder = dept.sortOrder || 0
  deptForm.isActive = dept.isActive !== false
  deptForm.description = dept.description || ''
  
  dialogVisible.value = true
}

const handleToggleStatus = async (dept: Department) => {
  const action = dept.isActive ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}部门 "${dept.name}" 吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    let result
    if (dept.isActive) {
      result = await departmentApi.disable(dept.id!)
    } else {
      result = await departmentApi.enable(dept.id!)
    }
    
    if (handleApiError(result)) {
      dept.isActive = !dept.isActive
      if (selectedDept.value?.id === dept.id) {
        selectedDept.value.isActive = dept.isActive
      }
      ElMessage.success(`${action}成功`)
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const handleDelete = async (dept: Department) => {
  if (dept.children?.length) {
    ElMessage.warning('该部门下有子部门，无法删除')
    return
  }
  
  try {
    await ElMessageBox.confirm(`确定要删除部门 "${dept.name}" 吗？`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const result = await departmentApi.delete(dept.id!)
    if (handleApiError(result)) {
      await loadDepartments()
      if (selectedDept.value?.id === dept.id) {
        selectedDept.value = null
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
  if (!deptFormRef.value) return
  
  await deptFormRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        if (isEdit.value && deptForm.id) {
          const result = await departmentApi.update(deptForm.id, {
            name: deptForm.name,
            description: deptForm.description,
            parentId: deptForm.parentId || undefined,
            sortOrder: deptForm.sortOrder
          })
          
          if (handleApiError(result)) {
            await loadDepartments()
            if (selectedDept.value?.id === deptForm.id) {
              selectedDept.value.name = deptForm.name
              selectedDept.value.description = deptForm.description
              selectedDept.value.sortOrder = deptForm.sortOrder
            }
            ElMessage.success('更新成功')
            dialogVisible.value = false
          }
        } else {
          const result = await departmentApi.create({
            name: deptForm.name,
            code: deptForm.code,
            description: deptForm.description,
            parentId: deptForm.parentId || undefined,
            sortOrder: deptForm.sortOrder
          })
          
          if (handleApiError(result) && result.data) {
            await loadDepartments()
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

onMounted(() => {
  loadDepartments()
})
</script>
