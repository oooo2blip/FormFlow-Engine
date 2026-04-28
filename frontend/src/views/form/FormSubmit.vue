<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-800">表单提交</h1>
      <el-input
        v-model="searchKeyword"
        placeholder="搜索表单名称"
        clearable
        style="width: 250px"
        prefix-icon="Search"
        @clear="loadTemplates"
        @keyup.enter="loadTemplates"
      />
    </div>
    
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="全部" name="all">
        <template v-if="displayTemplates.length > 0">
          <el-row :gutter="20">
            <el-col :span="8" v-for="template in displayTemplates" :key="template.id">
              <el-card class="shadow-sm hover:shadow-md transition-shadow cursor-pointer" @click="handleSubmit(template)">
                <template #header>
                  <div class="flex items-center justify-between">
                    <span class="font-medium text-gray-800 truncate" :title="template.name">
                      {{ template.name }}
                    </span>
                    <el-tag :type="getCategoryTagType(template.category)" size="small">
                      {{ template.category || '其他' }}
                    </el-tag>
                  </div>
                </template>
                
                <div class="space-y-3">
                  <p class="text-sm text-gray-500 line-clamp-2" :title="template.description">
                    {{ template.description || '暂无描述' }}
                  </p>
                  
                  <div class="flex items-center justify-between text-xs text-gray-400">
                    <span>
                      <el-icon class="mr-1"><Document /></el-icon>
                      {{ template.fields?.length || 0 }} 个字段
                    </span>
                    <span>
                      版本 v{{ template.version }}
                    </span>
                  </div>
                  
                  <el-divider class="my-3" />
                  
                  <div class="flex items-center justify-center">
                    <el-button type="primary" size="small">
                      <el-icon><Edit /></el-icon>
                      立即填写
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </template>
        
        <el-empty v-else description="暂无可用的表单模板" />
      </el-tab-pane>
      
      <el-tab-pane v-for="category in categories" :key="category" :label="category" :name="category">
        <template v-if="getTemplatesByCategory(category).length > 0">
          <el-row :gutter="20">
            <el-col :span="8" v-for="template in getTemplatesByCategory(category)" :key="template.id">
              <el-card class="shadow-sm hover:shadow-md transition-shadow cursor-pointer" @click="handleSubmit(template)">
                <template #header>
                  <div class="flex items-center justify-between">
                    <span class="font-medium text-gray-800 truncate" :title="template.name">
                      {{ template.name }}
                    </span>
                    <el-tag :type="getCategoryTagType(template.category)" size="small">
                      {{ template.category || '其他' }}
                    </el-tag>
                  </div>
                </template>
                
                <div class="space-y-3">
                  <p class="text-sm text-gray-500 line-clamp-2" :title="template.description">
                    {{ template.description || '暂无描述' }}
                  </p>
                  
                  <div class="flex items-center justify-between text-xs text-gray-400">
                    <span>
                      <el-icon class="mr-1"><Document /></el-icon>
                      {{ template.fields?.length || 0 }} 个字段
                    </span>
                    <span>
                      版本 v{{ template.version }}
                    </span>
                  </div>
                  
                  <el-divider class="my-3" />
                  
                  <div class="flex items-center justify-center">
                    <el-button type="primary" size="small">
                      <el-icon><Edit /></el-icon>
                      立即填写
                    </el-button>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </template>
        
        <el-empty v-else :description="'暂无' + category + '类表单'" />
      </el-tab-pane>
    </el-tabs>
    
    <el-dialog
      v-model="templateDetailVisible"
      :title="selectedTemplate?.name"
      width="600px"
      :close-on-click-modal="false"
    >
      <div v-if="selectedTemplate" class="space-y-4">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="模板编码">{{ selectedTemplate.code }}</el-descriptions-item>
          <el-descriptions-item label="版本">v{{ selectedTemplate.version }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ selectedTemplate.category || '其他' }}</el-descriptions-item>
          <el-descriptions-item label="发布状态">
            <el-tag :type="selectedTemplate.isPublished ? 'success' : 'warning'" size="small">
              {{ selectedTemplate.isPublished ? '已发布' : '未发布' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">
            {{ selectedTemplate.description || '暂无描述' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">表单字段预览</el-divider>
        
        <div class="bg-gray-50 p-4 rounded-lg">
          <div v-if="selectedTemplate.fields?.length > 0" class="space-y-3">
            <div
              v-for="(field, index) in selectedTemplate.fields"
              :key="field.id"
              class="flex items-center justify-between p-3 bg-white rounded border"
            >
              <div class="flex items-center">
                <span class="text-gray-400 mr-3">{{ index + 1 }}.</span>
                <span class="font-medium">{{ field.label }}</span>
                <el-tag v-if="field.required" type="danger" size="small" class="ml-2">必填</el-tag>
              </div>
              <el-tag size="small">{{ getFieldTypeText(field.type) }}</el-tag>
            </div>
          </div>
          <el-empty v-else description="暂无字段" :image-size="60" />
        </div>
      </div>
      
      <template #footer>
        <el-button @click="templateDetailVisible = false">取消</el-button>
        <el-button type="primary" @click="goToFillForm">
          <el-icon><EditPen /></el-icon>
          开始填写
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Document, Edit, EditPen } from '@element-plus/icons-vue'
import type { FormTemplate, ApiResponse } from '@/types'
import { formTemplateApi } from '@/api/formTemplate'

const router = useRouter()

const activeTab = ref('all')
const searchKeyword = ref('')
const templateDetailVisible = ref(false)
const selectedTemplate = ref<FormTemplate | null>(null)
const loading = ref(false)

const templates = ref<FormTemplate[]>([])

const handleApiError = (response: ApiResponse<any>): boolean => {
  if (!response.success) {
    ElMessage.error(response.message || '操作失败')
    return false
  }
  return true
}

const categories = computed(() => {
  const cats = new Set<string>()
  templates.value.forEach(t => {
    if (t.category) cats.add(t.category)
  })
  return Array.from(cats)
})

const displayTemplates = computed(() => {
  let result = templates.value
  
  if (searchKeyword.value) {
    result = result.filter(t => 
      t.name?.includes(searchKeyword.value) ||
      t.code?.includes(searchKeyword.value) ||
      t.description?.includes(searchKeyword.value)
    )
  }
  
  return result
})

const getTemplatesByCategory = (category: string) => {
  return displayTemplates.value.filter(t => t.category === category)
}

const getCategoryTagType = (category?: string): string => {
  const map: Record<string, string> = {
    '采购': 'primary',
    '报销': 'success',
    '人事': 'warning',
    '行政': 'info'
  }
  return map[category || ''] || 'info'
}

const getFieldTypeText = (type: string): string => {
  const map: Record<string, string> = {
    TEXT: '文本',
    NUMBER: '数字',
    SELECT: '下拉选择',
    DATE: '日期',
    RADIO: '单选',
    CHECKBOX: '多选',
    FILE: '文件上传'
  }
  return map[type] || type
}

const loadTemplates = async () => {
  loading.value = true
  try {
    const result = await formTemplateApi.getPublished()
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

const handleSubmit = (template: FormTemplate) => {
  if (!template.isPublished) {
    ElMessage.warning('该表单模板尚未发布，暂无法提交')
    return
  }
  if (!template.isEnabled) {
    ElMessage.warning('该表单模板已被禁用')
    return
  }
  
  selectedTemplate.value = template
  templateDetailVisible.value = true
}

const goToFillForm = () => {
  if (selectedTemplate.value) {
    templateDetailVisible.value = false
    router.push(`/form-submit/${selectedTemplate.value.id}`)
  }
}

onMounted(() => {
  loadTemplates()
})
</script>
