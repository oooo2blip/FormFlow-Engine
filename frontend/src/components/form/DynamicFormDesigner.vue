<template>
  <div class="flex h-full border border-gray-200 rounded-lg overflow-hidden bg-white">
    <div class="w-64 bg-gray-50 border-r border-gray-200 p-4 overflow-y-auto">
      <h3 class="text-sm font-medium text-gray-700 mb-4">字段组件</h3>
      <div class="space-y-2">
        <div
          v-for="item in fieldComponents"
          :key="item.type"
          class="flex items-center p-3 bg-white border border-gray-200 rounded-lg cursor-move hover:border-primary hover:bg-blue-50 transition"
          draggable="true"
          @dragstart="handleDragStart($event, item.type)"
        >
          <el-icon class="mr-2 text-primary"><component :is="item.icon" /></el-icon>
          <span class="text-sm text-gray-700">{{ item.label }}</span>
        </div>
      </div>
    </div>
    
    <div class="flex-1 p-6 overflow-y-auto">
      <div
        class="min-h-96 border-2 border-dashed border-gray-300 rounded-lg p-6 bg-gray-50"
        :class="{ 'border-primary bg-blue-50': isDragOver }"
        @dragover.prevent="isDragOver = true"
        @dragleave="isDragOver = false"
        @drop="handleDrop"
      >
        <div
          v-if="fields.length === 0"
          class="flex flex-col items-center justify-center h-64 text-gray-400"
        >
          <el-icon class="text-4xl mb-2"><DocumentAdd /></el-icon>
          <p>从左侧拖拽字段组件到此处</p>
          <p class="text-sm">或点击字段组件添加</p>
        </div>
        
        <div v-else class="space-y-4">
          <div
            v-for="(field, index) in fields"
            :key="field.id"
            class="relative p-4 border border-gray-200 rounded-lg bg-white hover:border-primary transition group"
          >
            <div class="absolute top-2 right-2 opacity-0 group-hover:opacity-100 transition flex gap-1">
              <el-button
                type="primary"
                link
                size="small"
                @click="handleEditField(index)"
              >
                <el-icon><Edit /></el-icon>
              </el-button>
              <el-button
                v-if="index > 0"
                type="primary"
                link
                size="small"
                @click="moveField(index, index - 1)"
              >
                <el-icon><ArrowUp /></el-icon>
              </el-button>
              <el-button
                v-if="index < fields.length - 1"
                type="primary"
                link
                size="small"
                @click="moveField(index, index + 1)"
              >
                <el-icon><ArrowDown /></el-icon>
              </el-button>
              <el-button
                type="danger"
                link
                size="small"
                @click="handleRemoveField(index)"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
            
            <div class="flex items-center mb-2">
              <span class="text-xs text-gray-400 mr-2">{{ index + 1 }}.</span>
              <span class="text-sm font-medium text-gray-700">{{ field.label }}</span>
              <el-tag v-if="field.required" type="danger" size="small" class="ml-2">必填</el-tag>
              <el-tag type="info" size="small" class="ml-2">{{ getFieldTypeLabel(field.type) }}</el-tag>
            </div>
            
            <div class="text-xs text-gray-500">
              字段名: {{ field.fieldName }}
              <template v-if="field.options && field.options.length > 0">
                | 选项: {{ field.options.map(o => o.label).join(', ') }}
              </template>
              <template v-if="field.defaultValue !== undefined && field.defaultValue !== null && field.defaultValue !== ''">
                | 默认值: {{ field.defaultValue }}
              </template>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div
      v-if="editingField !== null"
      class="w-80 bg-gray-50 border-l border-gray-200 p-4 overflow-y-auto"
    >
      <div class="flex items-center justify-between mb-4">
        <h3 class="text-sm font-medium text-gray-700">字段属性</h3>
        <el-button type="primary" link size="small" @click="editingField = null">
          关闭
        </el-button>
      </div>
      
      <el-form :model="currentField" label-position="top" label-width="100px">
        <el-form-item label="字段标签">
          <el-input v-model="currentField.label" placeholder="请输入字段标签" />
        </el-form-item>
        
        <el-form-item label="字段名称">
          <el-input v-model="currentField.fieldName" placeholder="请输入字段名称" />
        </el-form-item>
        
        <el-form-item label="是否必填">
          <el-switch v-model="currentField.required" />
        </el-form-item>
        
        <el-form-item label="占位符">
          <el-input v-model="currentField.placeholder" placeholder="请输入占位符" />
        </el-form-item>
        
        <el-form-item v-if="currentField.type === 'TEXT'" label="最大长度">
          <el-input-number v-model="currentField.maxLength" :min="0" style="width: 100%" />
        </el-form-item>
        
        <el-form-item v-if="currentField.type === 'NUMBER'" label="最小值">
          <el-input-number v-model="currentField.min" :precision="2" style="width: 100%" />
        </el-form-item>
        
        <el-form-item v-if="currentField.type === 'NUMBER'" label="最大值">
          <el-input-number v-model="currentField.max" :precision="2" style="width: 100%" />
        </el-form-item>
        
        <el-form-item label="默认值">
          <el-input
            v-if="currentField.type !== 'SELECT' && currentField.type !== 'RADIO' && currentField.type !== 'CHECKBOX' && currentField.type !== 'FILE'"
            v-model="currentField.defaultValue"
            placeholder="请输入默认值"
          />
          <el-select
            v-else-if="currentField.type === 'SELECT' || currentField.type === 'RADIO'"
            v-model="currentField.defaultValue"
            placeholder="请选择默认值"
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="option in currentField.options"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
          <el-select
            v-else-if="currentField.type === 'CHECKBOX'"
            v-model="currentField.defaultValue"
            placeholder="请选择默认值"
            multiple
            clearable
            style="width: 100%"
          >
            <el-option
              v-for="option in currentField.options"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </el-form-item>
        
        <template v-if="['SELECT', 'RADIO', 'CHECKBOX'].includes(currentField.type)">
          <el-divider content-position="left">选项配置</el-divider>
          
          <div class="space-y-2 mb-4">
            <div
              v-for="(option, index) in currentField.options"
              :key="index"
              class="flex items-center gap-2"
            >
              <el-input
                v-model="option.label"
                placeholder="显示值"
                size="small"
                style="flex: 1"
              />
              <el-input
                v-model="option.value"
                placeholder="实际值"
                size="small"
                style="flex: 1"
              />
              <el-button
                type="danger"
                link
                size="small"
                @click="currentField.options!.splice(index, 1)"
              >
                <el-icon><Delete /></el-icon>
              </el-button>
            </div>
          </div>
          
          <el-button
            type="primary"
            link
            size="small"
            @click="addOption"
          >
            <el-icon><Plus /></el-icon> 添加选项
          </el-button>
        </template>
        
        <template v-if="currentField.type === 'FILE'">
          <el-divider content-position="left">文件配置</el-divider>
          
          <el-form-item label="允许多文件">
            <el-switch v-model="currentField.multiple" />
          </el-form-item>
          
          <el-form-item label="支持格式">
            <el-input
              v-model="currentField.accept"
              placeholder="如: .pdf,.doc,.docx 或 image/*"
            />
          </el-form-item>
          
          <el-form-item label="最大大小(MB)">
            <el-input-number v-model="currentField.maxSize" :min="1" style="width: 100%" />
          </el-form-item>
        </template>
      </el-form>
      
      <div class="mt-6 pt-4 border-t border-gray-200">
        <el-button type="primary" class="w-full" @click="saveField">
          保存
        </el-button>
      </div>
    </div>
    
    <div
      v-else
      class="w-80 bg-gray-50 border-l border-gray-200 p-4 overflow-y-auto"
    >
      <div class="flex flex-col items-center justify-center h-full text-gray-400">
        <el-icon class="text-4xl mb-2"><Edit /></el-icon>
        <p class="text-sm">选择字段进行编辑</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { cloneDeep } from 'lodash-es'
import type { FormField, FieldType } from '@/types'
import { ElMessage } from 'element-plus'

const props = defineProps<{
  modelValue: FormField[]
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', fields: FormField[]): void
}>()

const fields = ref<FormField[]>([])
const isDragOver = ref(false)
const editingField = ref<number | null>(null)
const currentField = reactive<Partial<FormField>>({})

const fieldComponents = [
  { type: 'TEXT' as FieldType, label: '文本输入', icon: 'Edit' },
  { type: 'NUMBER' as FieldType, label: '数字输入', icon: 'Calculator' },
  { type: 'SELECT' as FieldType, label: '下拉选择', icon: 'ArrowDown' },
  { type: 'DATE' as FieldType, label: '日期选择', icon: 'Calendar' },
  { type: 'RADIO' as FieldType, label: '单选框', icon: 'CircleCheck' },
  { type: 'CHECKBOX' as FieldType, label: '多选框', icon: 'CheckBox' },
  { type: 'FILE' as FieldType, label: '文件上传', icon: 'Upload' }
]

watch(
  () => props.modelValue,
  (newVal) => {
    fields.value = cloneDeep(newVal || [])
  },
  { deep: true, immediate: true }
)

watch(
  fields,
  (newVal) => {
    emit('update:modelValue', cloneDeep(newVal))
  },
  { deep: true }
)

const getFieldTypeLabel = (type: FieldType): string => {
  const map: Record<FieldType, string> = {
    TEXT: '文本',
    NUMBER: '数字',
    SELECT: '下拉',
    DATE: '日期',
    RADIO: '单选',
    CHECKBOX: '多选',
    FILE: '文件'
  }
  return map[type] || type
}

const generateId = (): string => {
  return `field_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
}

const createField = (type: FieldType): FormField => {
  const base: FormField = {
    id: generateId(),
    fieldName: `field_${fields.value.length + 1}`,
    label: `字段${fields.value.length + 1}`,
    type: type,
    required: false,
    placeholder: '',
    defaultValue: type === 'CHECKBOX' ? [] : undefined
  }
  
  if (['SELECT', 'RADIO', 'CHECKBOX'].includes(type)) {
    base.options = [
      { label: '选项1', value: 'option1' },
      { label: '选项2', value: 'option2' }
    ]
  }
  
  if (type === 'FILE') {
    base.multiple = false
    base.accept = ''
    base.maxSize = 10
  }
  
  return base
}

const handleDragStart = (event: DragEvent, type: FieldType) => {
  event.dataTransfer?.setData('fieldType', type)
}

const handleDrop = (event: DragEvent) => {
  isDragOver.value = false
  const type = event.dataTransfer?.getData('fieldType') as FieldType
  if (type) {
    const field = createField(type)
    fields.value.push(field)
  }
}

const handleEditField = (index: number) => {
  editingField.value = index
  Object.assign(currentField, cloneDeep(fields.value[index]))
}

const handleRemoveField = (index: number) => {
  fields.value.splice(index, 1)
  if (editingField.value === index) {
    editingField.value = null
  } else if (editingField.value !== null && editingField.value > index) {
    editingField.value--
  }
}

const moveField = (fromIndex: number, toIndex: number) => {
  const field = fields.value.splice(fromIndex, 1)[0]
  fields.value.splice(toIndex, 0, field)
}

const addOption = () => {
  if (!currentField.options) {
    currentField.options = []
  }
  const index = currentField.options.length + 1
  currentField.options.push({
    label: `选项${index}`,
    value: `option${index}`
  })
}

const saveField = () => {
  if (editingField.value === null) return
  
  if (!currentField.label) {
    ElMessage.error('请输入字段标签')
    return
  }
  
  if (!currentField.fieldName) {
    ElMessage.error('请输入字段名称')
    return
  }
  
  fields.value[editingField.value] = currentField as FormField
  ElMessage.success('保存成功')
}

const getFields = (): FormField[] => {
  return cloneDeep(fields.value)
}

defineExpose({
  getFields
})
</script>
