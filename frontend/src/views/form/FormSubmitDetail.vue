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
        <el-button @click="handleSaveDraft">
          <el-icon><Save /></el-icon>
          保存草稿
        </el-button>
        <el-button type="primary" @click="handleSubmit">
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
        <el-button type="primary" @click="doSubmit">确认提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Save, Upload } from '@element-plus/icons-vue'
import type { FormTemplate, FormField } from '@/types'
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

const requiredFieldCount = computed(() => {
  return template.value?.fields?.filter(f => f.required).length || 0
})

const optionalFieldCount = computed(() => {
  return (template.value?.fields?.length || 0) - requiredFieldCount.value
})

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

const loadTemplate = (id: number) => {
  const mockTemplate: FormTemplate = {
    id: id,
    name: '采购申请单',
    code: 'PURCHASE_001',
    description: '用于采购物资的申请单，包括物品名称、数量、预估金额等信息',
    category: '采购',
    fields: [
      {
        id: 'field_1',
        fieldName: 'itemName',
        label: '物品名称',
        type: 'TEXT',
        required: true,
        placeholder: '请输入物品名称'
      },
      {
        id: 'field_2',
        fieldName: 'quantity',
        label: '数量',
        type: 'NUMBER',
        required: true,
        min: 1,
        max: 10000,
        defaultValue: 1
      },
      {
        id: 'field_3',
        fieldName: 'unit',
        label: '单位',
        type: 'SELECT',
        required: true,
        options: [
          { label: '个', value: 'ge' },
          { label: '台', value: 'tai' },
          { label: '套', value: 'tao' },
          { label: '箱', value: 'xiang' },
          { label: '千克', value: 'kg' },
          { label: '米', value: 'm' }
        ],
        defaultValue: 'ge'
      },
      {
        id: 'field_4',
        fieldName: 'unitPrice',
        label: '单价（元）',
        type: 'NUMBER',
        required: true,
        min: 0,
        placeholder: '请输入预估单价'
      },
      {
        id: 'field_5',
        fieldName: 'totalAmount',
        label: '预估总金额（元）',
        type: 'NUMBER',
        required: true,
        min: 0,
        placeholder: '请输入预估总金额'
      },
      {
        id: 'field_6',
        fieldName: 'urgency',
        label: '紧急程度',
        type: 'RADIO',
        required: true,
        options: [
          { label: '紧急（需特批）', value: 'urgent' },
          { label: '一般', value: 'normal' },
          { label: '低', value: 'low' }
        ],
        defaultValue: 'normal'
      },
      {
        id: 'field_7',
        fieldName: 'expectedDate',
        label: '期望到货日期',
        type: 'DATE',
        required: false,
        placeholder: '请选择期望到货日期'
      },
      {
        id: 'field_8',
        fieldName: 'reason',
        label: '采购原因',
        type: 'TEXT',
        required: false,
        placeholder: '请简要说明采购原因'
      },
      {
        id: 'field_9',
        fieldName: 'attachment',
        label: '相关附件',
        type: 'FILE',
        required: false,
        multiple: true,
        accept: '.pdf,.doc,.docx,.jpg,.png',
        maxSize: 10,
        placeholder: '可上传相关附件（如报价单、参考图片等）'
      }
    ],
    version: 2,
    isEnabled: true,
    isPublished: true,
    createdAt: '2024-04-20T10:30:00',
    updatedAt: '2024-04-25T14:20:00'
  }
  
  template.value = mockTemplate
  
  hasWorkflow.value = true
  workflowNodes.value = [
    { id: '1', type: 'START', name: '提交申请' },
    { id: '2', type: 'APPROVAL', name: '部门主管审批' },
    { id: '3', type: 'APPROVAL', name: '财务审批' },
    { id: '4', type: 'END', name: '审批完成' }
  ]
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
  
  ElMessage.success('草稿保存成功')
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

const doSubmit = () => {
  submitConfirmVisible.value = false
  
  ElMessage.success('提交成功')
  router.push('/my-forms')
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
