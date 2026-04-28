<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-800">表单模板管理</h1>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新建模板
      </el-button>
    </div>
    
    <el-card class="shadow-sm">
      <template #header>
        <div class="flex items-center justify-between">
          <span class="text-gray-700 font-medium">模板列表</span>
          <div class="flex gap-2">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索模板名称"
              clearable
              style="width: 200px"
              @clear="loadTemplates"
              @keyup.enter="searchTemplates"
            >
              <template #append>
                <el-button :icon="Search" @click="searchTemplates" />
              </template>
            </el-input>
          </div>
        </div>
      </template>
      
      <el-table :data="filteredTemplates" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="模板名称" width="200" />
        <el-table-column prop="code" label="模板编码" width="150" />
        <el-table-column prop="category" label="分类" width="120" />
        <el-table-column prop="fields" label="字段数量" width="100">
          <template #default="{ row }">
            {{ row.fields?.length || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="version" label="版本" width="80" />
        <el-table-column prop="isEnabled" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isEnabled ? 'success' : 'info'">
              {{ row.isEnabled ? '已启用' : '已禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isPublished" label="发布状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isPublished ? 'primary' : 'warning'">
              {{ row.isPublished ? '已发布' : '未发布' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleDesign(row)">设计</el-button>
            <el-button
              :type="row.isPublished ? 'warning' : 'success'"
              link
              @click="handlePublish(row)"
            >
              {{ row.isPublished ? '取消发布' : '发布' }}
            </el-button>
            <el-button
              :type="row.isEnabled ? 'danger' : 'primary'"
              link
              @click="handleEnable(row)"
            >
              {{ row.isEnabled ? '禁用' : '启用' }}
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import type { FormTemplate } from '@/types'
import dayjs from 'dayjs'

const router = useRouter()

const templates = ref<FormTemplate[]>([])
const searchKeyword = ref('')
const loading = ref(false)

const filteredTemplates = computed(() => {
  if (!searchKeyword.value) return templates.value
  return templates.value.filter(t => 
    t.name.includes(searchKeyword.value) ||
    t.code?.includes(searchKeyword.value) ||
    t.category?.includes(searchKeyword.value)
  )
})

const formatDate = (date: string) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const loadTemplates = () => {
  loading.value = true
  
  templates.value = [
    {
      id: 1,
      name: '采购申请单',
      code: 'PURCHASE_001',
      description: '用于采购物资的申请单',
      category: '采购',
      fields: [
        { id: 'f1', fieldName: 'itemName', label: '物品名称', type: 'TEXT', required: true },
        { id: 'f2', fieldName: 'quantity', label: '数量', type: 'NUMBER', required: true },
        { id: 'f3', fieldName: 'amount', label: '金额', type: 'NUMBER', required: true },
        { id: 'f4', fieldName: 'reason', label: '采购原因', type: 'TEXT', required: false }
      ],
      version: 2,
      isEnabled: true,
      isPublished: true,
      createdAt: '2024-04-20T10:30:00',
      updatedAt: '2024-04-25T14:20:00'
    },
    {
      id: 2,
      name: '差旅费报销单',
      code: 'EXPENSE_001',
      description: '用于差旅费用的报销',
      category: '报销',
      fields: [
        { id: 'f1', fieldName: 'startDate', label: '开始日期', type: 'DATE', required: true },
        { id: 'f2', fieldName: 'endDate', label: '结束日期', type: 'DATE', required: true },
        { id: 'f3', fieldName: 'destination', label: '目的地', type: 'TEXT', required: true },
        { id: 'f4', fieldName: 'totalAmount', label: '总金额', type: 'NUMBER', required: true },
        { id: 'f5', fieldName: 'attachment', label: '附件', type: 'FILE', required: false }
      ],
      version: 1,
      isEnabled: true,
      isPublished: true,
      createdAt: '2024-04-18T09:00:00',
      updatedAt: '2024-04-18T09:00:00'
    },
    {
      id: 3,
      name: '请假申请单',
      code: 'LEAVE_001',
      description: '用于员工请假申请',
      category: '人事',
      fields: [
        { id: 'f1', fieldName: 'leaveType', label: '请假类型', type: 'SELECT', required: true, options: [
          { label: '年假', value: 'annual' },
          { label: '病假', value: 'sick' },
          { label: '事假', value: 'personal' },
          { label: '婚假', value: 'marriage' }
        ]},
        { id: 'f2', fieldName: 'startDate', label: '开始日期', type: 'DATE', required: true },
        { id: 'f3', fieldName: 'endDate', label: '结束日期', type: 'DATE', required: true },
        { id: 'f4', fieldName: 'reason', label: '请假原因', type: 'TEXT', required: true }
      ],
      version: 1,
      isEnabled: false,
      isPublished: false,
      createdAt: '2024-04-15T16:30:00',
      updatedAt: '2024-04-15T16:30:00'
    }
  ]
  
  loading.value = false
}

const searchTemplates = () => {
}

const handleCreate = () => {
  router.push('/form-templates/create')
}

const handleEdit = (row: FormTemplate) => {
  router.push(`/form-templates/${row.id}/edit`)
}

const handleDesign = (row: FormTemplate) => {
  router.push(`/form-templates/${row.id}/edit`)
}

const handlePublish = (row: FormTemplate) => {
  const action = row.isPublished ? '取消发布' : '发布'
  ElMessageBox.confirm(`确定要${action}该模板吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.isPublished = !row.isPublished
    ElMessage.success(`${action}成功`)
  }).catch(() => {})
}

const handleEnable = (row: FormTemplate) => {
  const action = row.isEnabled ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${action}该模板吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.isEnabled = !row.isEnabled
    ElMessage.success(`${action}成功`)
  }).catch(() => {})
}

const handleDelete = (row: FormTemplate) => {
  ElMessageBox.confirm('确定要删除该模板吗？删除后无法恢复。', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = templates.value.findIndex(t => t.id === row.id)
    if (index > -1) {
      templates.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

onMounted(() => {
  loadTemplates()
})
</script>
