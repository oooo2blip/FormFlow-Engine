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
        @keyup.enter="searchTemplates"
      />
    </div>
    
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="全部" name="all">
        <template v-if="filteredTemplates.length > 0">
          <el-row :gutter="20">
            <el-col :span="8" v-for="template in filteredTemplates" :key="template.id">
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
import type { FormTemplate } from '@/types'

const router = useRouter()

const activeTab = ref('all')
const searchKeyword = ref('')
const templateDetailVisible = ref(false)
const selectedTemplate = ref<FormTemplate | null>(null)

const templates = ref<FormTemplate[]>([])

const categories = computed(() => {
  const cats = new Set<string>()
  templates.value.forEach(t => {
    if (t.category) cats.add(t.category)
  })
  return Array.from(cats)
})

const filteredTemplates = computed(() => {
  let result = templates.value
  
  if (searchKeyword.value) {
    result = result.filter(t => 
      t.name.includes(searchKeyword.value) ||
      t.code?.includes(searchKeyword.value) ||
      t.description?.includes(searchKeyword.value)
    )
  }
  
  return result
})

const getTemplatesByCategory = (category: string) => {
  return filteredTemplates.value.filter(t => t.category === category)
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

const loadTemplates = () => {
  templates.value = [
    {
      id: 1,
      name: '采购申请单',
      code: 'PURCHASE_001',
      description: '用于采购物资的申请单，包括物品名称、数量、预估金额等信息',
      category: '采购',
      fields: [
        { id: 'f1', fieldName: 'itemName', label: '物品名称', type: 'TEXT', required: true },
        { id: 'f2', fieldName: 'quantity', label: '数量', type: 'NUMBER', required: true },
        { id: 'f3', fieldName: 'amount', label: '预估金额', type: 'NUMBER', required: true },
        { id: 'f4', fieldName: 'reason', label: '采购原因', type: 'TEXT', required: false },
        { id: 'f5', fieldName: 'urgency', label: '紧急程度', type: 'SELECT', required: true, options: [
          { label: '紧急', value: 'urgent' },
          { label: '一般', value: 'normal' },
          { label: '低', value: 'low' }
        ]}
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
      description: '用于差旅费用的报销，包括出差日期、目的地、费用明细等',
      category: '报销',
      fields: [
        { id: 'f1', fieldName: 'startDate', label: '开始日期', type: 'DATE', required: true },
        { id: 'f2', fieldName: 'endDate', label: '结束日期', type: 'DATE', required: true },
        { id: 'f3', fieldName: 'destination', label: '目的地', type: 'TEXT', required: true },
        { id: 'f4', fieldName: 'totalAmount', label: '总金额', type: 'NUMBER', required: true },
        { id: 'f5', fieldName: 'attachment', label: '票据附件', type: 'FILE', required: true, multiple: true }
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
      description: '用于员工请假申请，支持年假、病假、事假等多种类型',
      category: '人事',
      fields: [
        { id: 'f1', fieldName: 'leaveType', label: '请假类型', type: 'SELECT', required: true, options: [
          { label: '年假', value: 'annual' },
          { label: '病假', value: 'sick' },
          { label: '事假', value: 'personal' },
          { label: '婚假', value: 'marriage' },
          { label: '产假', value: 'maternity' }
        ]},
        { id: 'f2', fieldName: 'startDate', label: '开始日期', type: 'DATE', required: true },
        { id: 'f3', fieldName: 'endDate', label: '结束日期', type: 'DATE', required: true },
        { id: 'f4', fieldName: 'reason', label: '请假原因', type: 'TEXT', required: true },
        { id: 'f5', fieldName: 'isEmergency', label: '是否紧急', type: 'RADIO', required: true, options: [
          { label: '是', value: true },
          { label: '否', value: false }
        ]}
      ],
      version: 1,
      isEnabled: true,
      isPublished: true,
      createdAt: '2024-04-15T16:30:00',
      updatedAt: '2024-04-15T16:30:00'
    },
    {
      id: 4,
      name: '办公用品领用单',
      code: 'SUPPLY_001',
      description: '用于办公用品的领用申请',
      category: '行政',
      fields: [
        { id: 'f1', fieldName: 'items', label: '领用物品', type: 'CHECKBOX', required: true, options: [
          { label: '笔记本', value: 'notebook' },
          { label: '笔', value: 'pen' },
          { label: '文件夹', value: 'folder' },
          { label: '打印纸', value: 'paper' },
          { label: '其他', value: 'other' }
        ]},
        { id: 'f2', fieldName: 'quantity', label: '数量', type: 'NUMBER', required: true },
        { id: 'f3', fieldName: 'reason', label: '领用说明', type: 'TEXT', required: false }
      ],
      version: 1,
      isEnabled: true,
      isPublished: true,
      createdAt: '2024-04-10T10:00:00',
      updatedAt: '2024-04-10T10:00:00'
    }
  ]
}

const searchTemplates = () => {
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
