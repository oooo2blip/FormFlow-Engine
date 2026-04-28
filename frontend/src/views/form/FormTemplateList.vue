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
              @keyup.enter="loadTemplates"
            >
              <template #append>
                <el-button :icon="Search" @click="loadTemplates" />
              </template>
            </el-input>
          </div>
        </div>
      </template>
      
      <el-table :data="displayTemplates" style="width: 100%" v-loading="loading">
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
import type { FormTemplate, ApiResponse } from '@/types'
import { formTemplateApi } from '@/api/formTemplate'
import dayjs from 'dayjs'

const router = useRouter()

const templates = ref<FormTemplate[]>([])
const searchKeyword = ref('')
const loading = ref(false)

const displayTemplates = computed(() => {
  if (!searchKeyword.value) return templates.value
  return templates.value.filter(t => 
    t.name?.includes(searchKeyword.value) ||
    t.code?.includes(searchKeyword.value) ||
    t.category?.includes(searchKeyword.value)
  )
})

const formatDate = (date: string) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const handleApiError = (response: ApiResponse<any>): boolean => {
  if (!response.success) {
    ElMessage.error(response.message || '操作失败')
    return false
  }
  return true
}

const loadTemplates = async () => {
  loading.value = true
  try {
    const result = await formTemplateApi.getAllForAdmin()
    if (handleApiError(result) && result.data) {
      templates.value = result.data
    }
  } catch (error) {
    console.error('加载模板列表失败:', error)
    ElMessage.error('加载模板列表失败')
  } finally {
    loading.value = false
  }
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

const handlePublish = async (row: FormTemplate) => {
  const action = row.isPublished ? '取消发布' : '发布'
  try {
    await ElMessageBox.confirm(`确定要${action}该模板吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    let result
    if (row.isPublished) {
      result = await formTemplateApi.unpublish(row.id!)
    } else {
      result = await formTemplateApi.publish(row.id!)
    }
    
    if (handleApiError(result)) {
      row.isPublished = !row.isPublished
      ElMessage.success(`${action}成功`)
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const handleEnable = async (row: FormTemplate) => {
  const action = row.isEnabled ? '禁用' : '启用'
  try {
    await ElMessageBox.confirm(`确定要${action}该模板吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    let result
    if (row.isEnabled) {
      result = await formTemplateApi.disable(row.id!)
    } else {
      result = await formTemplateApi.enable(row.id!)
    }
    
    if (handleApiError(result)) {
      row.isEnabled = !row.isEnabled
      ElMessage.success(`${action}成功`)
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('操作失败:', error)
    }
  }
}

const handleDelete = async (row: FormTemplate) => {
  try {
    await ElMessageBox.confirm('确定要删除该模板吗？删除后无法恢复。', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const result = await formTemplateApi.delete(row.id!)
    if (handleApiError(result)) {
      const index = templates.value.findIndex(t => t.id === row.id)
      if (index > -1) {
        templates.value.splice(index, 1)
      }
      ElMessage.success('删除成功')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

onMounted(() => {
  loadTemplates()
})
</script>
