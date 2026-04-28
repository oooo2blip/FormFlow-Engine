<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-4">
        <el-button link @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <div>
          <h1 class="text-2xl font-bold text-gray-800">{{ template?.name }}</h1>
          <p class="text-sm text-gray-500">{{ template?.description }}</p>
        </div>
      </div>
      <div class="flex gap-2">
        <el-button @click="handleSaveDraft" :loading="saving">
          <el-icon><Save /></el-icon>
          保存草稿
        </el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          <el-icon><Upload /></el-icon>
          提交审批
        </el-button>
      </div>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="shadow-sm">
          <template #header>
            <div class="flex items-center justify-between">
              <span class="text-gray-700 font-medium">填写表单</span>
              <span class="text-xs text-gray-400">
                字段数：{{ template?.fields?.length || 0 }} | 必填字段：{{ requiredFieldCount }}
              </span>
            </div>
          </template>
          
          <div class="max-w-3xl mx-auto" v-if="template && template.fields">
            <DynamicFormRenderer
              ref="formRendererRef"
              :fields="template.fields"
              :initial-data="formData"
              :disabled="false"
            />
          </div>
          
          <el-empty v-else description="该表单模板暂无字段" />
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="shadow-sm">
          <template #header>
            <span class="text-gray-700 font-medium">表单信息</span>
          </template>
          
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="模板名称">{{ template?.name }}</el-descriptions-item>
            <el-descriptions-item label="模板编码">{{ template?.code }}</el-descriptions-item>
            <el-descriptions-item label="版本">v{{ template?.version }}</el-descriptions-item>
            <el-descriptions-item label="分类">{{ template?.category || '其他' }}</el-descriptions-item>
            <el-descriptions-item label="创建时间">
              {{ formatDate(template?.createdAt) }}
            </el-descriptions-item>
          </el-descriptions>
          
          <el-divider />
          
          <div class="space-y-3">
            <div class="flex items-center justify-between">
              <span class="text-sm text-gray-600">字段总数</span>
              <el-tag size="small">{{ template?.fields?.length || 0 }}</el-tag>
            </div>
            <div class="flex items-center justify-between">
              <span class="text-sm text-gray-600">必填字段</span>
              <el-tag type="danger" size="small">{{ requiredFieldCount }}</el-tag>
            </div>
            <div class="flex items-center justify-between">
              <span class="text-sm text-gray-600">可选字段</span>
              <el-tag type="info" size="small">{{ optionalFieldCount }}</el-tag>
            </div>
          </div>
          
          <el-divider content-position="left">审批流程</el-divider>
          
          <div v-if="hasWorkflow" class="space-y-3">
            <el-timeline>
              <el-timeline-item
                v-for="(node, index) in workflowNodes"
                :key="index"
                :type="getTimelineType(index)"
              >
                <h4 class="text-sm font-medium">{{ node.name }}</h4>
                <p class="text-xs text-gray-500">{{ getNodeTypeText(node.type) }}</p>
              </el-timeline-item>
            </el-timeline>
          </div>
          
          <el-empty v-else description="无需审批，提交后直接完成" :image-size="60" />
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog
      v-model="submitConfirmVisible"
      title="确认提交"
      width="400px"
    >
      <div class="space-y-3">
        <p class="text-gray-700">确定要提交此表单吗？</p>
        <p class="text-sm text-gray-500">
          提交后将进入审批流程，您可以在"我的表单"中查看审批进度。
        </p>
        
        <el-alert
          v-if="hasWorkflow"
          title="审批流程"
          type="info"
          :closable="false"
          show-icon
        >
          <template #default>
            <span class="text-xs">
              {{ workflowNodes.map(n => n.name).join(' → ') }}
            </span>
          </template>
        </el-alert>
      </div>
      
      <template #footer>
        <el-button @click="submitConfirmVisible = false">取消</el-button>
        <el-button type="primary" @click="doSubmit" :loading="submitting">确认提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Save, Upload } from '@element-plus/icons-vue'
import type { FormTemplate, FormField, ApiResponse } from '@/types'
import { formTemplateApi } from '@/api/formTemplate'
import { formInstanceApi } from '@/api/formInstance'
import DynamicFormRenderer from '@/components/form/DynamicFormRenderer.vue'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()

const templateId = computed(() => route.params.templateId ? Number(route.params.templateId) : null)

const formRendererRef = ref()
const template = ref<FormTemplate | null>(null)
const formData = ref<Record<string, any>>({})
const submitConfirmVisible = ref(false)
const hasWorkflow = ref(false)
const workflowNodes = ref<Array<{ id: string; type: string; name: string }>>([])
const loading = ref(false)
const saving = ref(false)
const submitting = ref(false)

const requiredFieldCount = computed(() => {
  return template.value?.fields?.filter(f => f.required).length || 0
})

const optionalFieldCount = computed(() => {
  return (template.value?.fields?.length || 0) - requiredFieldCount.value
})

const handleApiError = (response: ApiResponse<any>): boolean => {
  if (!response.success) {
    ElMessage.error(response.message || '操作失败')
    return false
  }
  return true
}

const formatDate = (date?: string) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const getTimelineType = (index: number): string => {
  if (index === 0) return 'primary'
  return 'info'
}

const getNodeTypeText = (type: string): string => {
  const map: Record<string, string> = {
    START: '开始节点',
    APPROVAL: '审批节点',
    CONDITION: '条件节点',
    END: '结束节点'
  }
  return map[type] || type
}

const loadTemplate = async (id: number) => {
  loading.value = true
  try {
    const result = await formTemplateApi.getById(id)
    if (handleApiError(result) && result.data) {
      template.value = result.data
      
      if (result.data.workflowDefinition) {
        hasWorkflow.value = true
        const nodes = result.data.workflowDefinition.nodes || []
        workflowNodes.value = nodes.map((n: any) => ({
          id: n.id?.toString() || '',
          type: n.type || 'APPROVAL',
          name: n.name || '审批节点'
        }))
      } else {
        hasWorkflow.value = false
        workflowNodes.value = []
      }
    }
  } catch (error) {
    console.error('加载模板失败:', error)
    ElMessage.error('加载模板失败')
  } finally {
    loading.value = false
  }
}

const handleBack = () => {
  router.push('/form-submit')
}

const handleSaveDraft = async () => {
  const valid = await formRendererRef.value?.validate()
  if (valid === false) {
    ElMessage.warning('请先完成必填字段')
    return
  }
  
  const data = formRendererRef.value?.getData()
  if (data) {
    formData.value = data
  }
  
  if (!templateId.value) {
    ElMessage.error('模板ID不存在')
    return
  }
  
  saving.value = true
  try {
    const result = await formInstanceApi.createDraft({
      templateId: templateId.value,
      formData: formData.value
    })
    
    if (handleApiError(result)) {
      ElMessage.success('草稿保存成功')
    }
  } catch (error) {
    console.error('保存草稿失败:', error)
    ElMessage.error('保存草稿失败')
  } finally {
    saving.value = false
  }
}

const handleSubmit = async () => {
  const valid = await formRendererRef.value?.validate()
  if (valid === false) {
    ElMessage.warning('请先完成所有必填字段')
    return
  }
  
  const data = formRendererRef.value?.getData()
  if (data) {
    formData.value = data
  }
  
  submitConfirmVisible.value = true
}

const doSubmit = async () => {
  if (!templateId.value) {
    ElMessage.error('模板ID不存在')
    return
  }
  
  submitConfirmVisible.value = false
  submitting.value = true
  
  try {
    const result = await formInstanceApi.submit({
      templateId: templateId.value,
      formData: formData.value
    })
    
    if (handleApiError(result)) {
      ElMessage.success('提交成功')
      router.push('/my-forms')
    }
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('提交失败')
  } finally {
    submitting.value = false
  }
}

watch(
  templateId,
  (id) => {
    if (id) {
      loadTemplate(id)
    }
  },
  { immediate: true }
)

onMounted(() => {
  if (templateId.value) {
    loadTemplate(templateId.value)
  }
})
</script>
