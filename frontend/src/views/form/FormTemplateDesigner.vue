<template>
  <div class="space-y-6 h-full flex flex-col">
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-4">
        <el-button link @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <h1 class="text-2xl font-bold text-gray-800">
          {{ isEdit ? '编辑表单模板' : '新建表单模板' }}
        </h1>
      </div>
      <div class="flex gap-2">
        <el-button @click="handleSave">
          <el-icon><Save /></el-icon>
          保存
        </el-button>
        <el-button type="primary" @click="handlePublish">
          <el-icon><Upload /></el-icon>
          保存并发布
        </el-button>
      </div>
    </div>
    
    <el-card class="shadow-sm">
      <template #header>
        <span class="text-gray-700 font-medium">基本信息</span>
      </template>
      
      <el-form
        :model="formData"
        :rules="formRules"
        ref="basicFormRef"
        label-position="top"
        class="grid grid-cols-1 md:grid-cols-3 gap-4"
      >
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入模板名称" />
        </el-form-item>
        
        <el-form-item label="模板编码" prop="code">
          <el-input v-model="formData.code" placeholder="请输入模板编码" />
        </el-form-item>
        
        <el-form-item label="分类" prop="category">
          <el-select v-model="formData.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="采购" value="采购" />
            <el-option label="报销" value="报销" />
            <el-option label="人事" value="人事" />
            <el-option label="行政" value="行政" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="描述" prop="description" class="md:col-span-3">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="2"
            placeholder="请输入模板描述"
          />
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="shadow-sm flex-1 flex flex-col">
      <template #header>
        <div class="flex items-center justify-between">
          <span class="text-gray-700 font-medium">表单设计</span>
          <div class="flex gap-2">
            <el-button type="primary" link size="small" @click="previewVisible = true">
              <el-icon><View /></el-icon>
              预览表单
            </el-button>
          </div>
        </div>
      </template>
      
      <div class="flex-1 min-h-[500px]">
        <DynamicFormDesigner v-model="formData.fields" ref="designerRef" />
      </div>
    </el-card>
    
    <el-dialog
      v-model="previewVisible"
      title="表单预览"
      width="600px"
      :close-on-click-modal="false"
    >
      <div class="p-4">
        <DynamicFormRenderer
          :fields="formData.fields"
          :disabled="false"
          ref="previewFormRef"
        />
      </div>
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Save, Upload, View } from '@element-plus/icons-vue'
import type { FormTemplate, FormField } from '@/types'
import DynamicFormDesigner from '@/components/form/DynamicFormDesigner.vue'
import DynamicFormRenderer from '@/components/form/DynamicFormRenderer.vue'

const router = useRouter()
const route = useRoute()

const isEdit = computed(() => !!route.params.id)
const templateId = computed(() => route.params.id ? Number(route.params.id) : null)

const basicFormRef = ref<FormInstance>()
const designerRef = ref()
const previewFormRef = ref()
const previewVisible = ref(false)

const formData = reactive<Partial<FormTemplate>>({
  name: '',
  code: '',
  category: '',
  description: '',
  fields: [] as FormField[],
  version: 1,
  isEnabled: true,
  isPublished: false
})

const formRules: FormRules = {
  name: [
    { required: true, message: '请输入模板名称', trigger: 'blur' },
    { min: 2, max: 100, message: '名称长度必须在 2-100 个字符之间', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入模板编码', trigger: 'blur' },
    { min: 2, max: 50, message: '编码长度必须在 2-50 个字符之间', trigger: 'blur' }
  ]
}

const handleBack = () => {
  ElMessageBox.confirm('是否保存当前更改？', '提示', {
    confirmButtonText: '保存',
    cancelButtonText: '不保存',
    type: 'warning'
  }).then(() => {
    handleSave()
  }).catch(() => {
    router.push('/form-templates')
  })
}

const handleSave = async () => {
  if (!basicFormRef.value) return
  
  await basicFormRef.value.validate(async (valid) => {
    if (valid) {
      if (formData.fields!.length === 0) {
        ElMessage.warning('请至少添加一个表单字段')
        return
      }
      
      ElMessage.success('保存成功')
    }
  })
}

const handlePublish = async () => {
  await handleSave()
  
  ElMessageBox.confirm('确定要发布该模板吗？发布后用户可以提交表单。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    formData.isPublished = true
    ElMessage.success('发布成功')
    router.push('/form-templates')
  }).catch(() => {})
}

const loadTemplate = (id: number) => {
  const mockData: FormTemplate = {
    id: id,
    name: '采购申请单',
    code: 'PURCHASE_001',
    description: '用于采购物资的申请单',
    category: '采购',
    fields: [
      {
        id: 'field_1714000000000_abc123',
        fieldName: 'itemName',
        label: '物品名称',
        type: 'TEXT',
        required: true,
        placeholder: '请输入物品名称'
      },
      {
        id: 'field_1714000001000_def456',
        fieldName: 'quantity',
        label: '数量',
        type: 'NUMBER',
        required: true,
        min: 1,
        max: 10000
      },
      {
        id: 'field_1714000002000_ghi789',
        fieldName: 'amount',
        label: '预估金额',
        type: 'NUMBER',
        required: true,
        min: 0,
        placeholder: '请输入预估金额'
      },
      {
        id: 'field_1714000003000_jkl012',
        fieldName: 'urgency',
        label: '紧急程度',
        type: 'SELECT',
        required: true,
        options: [
          { label: '紧急', value: 'urgent' },
          { label: '一般', value: 'normal' },
          { label: '低', value: 'low' }
        ],
        defaultValue: 'normal'
      },
      {
        id: 'field_1714000004000_mno345',
        fieldName: 'reason',
        label: '采购原因',
        type: 'TEXT',
        required: false,
        placeholder: '请简要说明采购原因'
      },
      {
        id: 'field_1714000005000_pqr678',
        fieldName: 'attachment',
        label: '附件',
        type: 'FILE',
        required: false,
        multiple: true,
        accept: '.pdf,.doc,.docx,.jpg,.png',
        maxSize: 10
      }
    ],
    version: 2,
    isEnabled: true,
    isPublished: true,
    createdAt: '2024-04-20T10:30:00',
    updatedAt: '2024-04-25T14:20:00'
  }
  
  Object.assign(formData, mockData)
}

onMounted(() => {
  if (isEdit.value && templateId.value) {
    loadTemplate(templateId.value)
  }
})
</script>
