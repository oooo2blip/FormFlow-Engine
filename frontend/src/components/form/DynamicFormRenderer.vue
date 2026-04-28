<template>
  <el-form
    ref="formRef"
    :model="formData"
    :rules="formRules"
    label-position="top"
    :disabled="disabled"
  >
    <div v-for="field in fields" :key="field.id" class="mb-4">
      <el-form-item
        :label="field.label"
        :prop="field.id"
        :required="field.required"
      >
        <template v-if="field.type === 'TEXT'">
          <el-input
            v-model="formData[field.id]"
            :placeholder="field.placeholder || '请输入' + field.label"
            :maxlength="field.maxLength"
            :minlength="field.minLength"
            :show-word-limit="!!field.maxLength"
            clearable
          />
        </template>
        
        <template v-else-if="field.type === 'NUMBER'">
          <el-input-number
            v-model="formData[field.id]"
            :placeholder="field.placeholder || '请输入' + field.label"
            :min="field.min"
            :max="field.max"
            :precision="2"
            style="width: 100%"
          />
        </template>
        
        <template v-else-if="field.type === 'SELECT'">
          <el-select
            v-model="formData[field.id]"
            :placeholder="field.placeholder || '请选择' + field.label"
            :multiple="field.multiple"
            clearable
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="option in field.options"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            />
          </el-select>
        </template>
        
        <template v-else-if="field.type === 'DATE'">
          <el-date-picker
            v-model="formData[field.id]"
            type="date"
            :placeholder="field.placeholder || '请选择' + field.label"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </template>
        
        <template v-else-if="field.type === 'RADIO'">
          <el-radio-group v-model="formData[field.id]">
            <el-radio
              v-for="option in field.options"
              :key="option.value"
              :value="option.value"
            >
              {{ option.label }}
            </el-radio>
          </el-radio-group>
        </template>
        
        <template v-else-if="field.type === 'CHECKBOX'">
          <el-checkbox-group v-model="formData[field.id]">
            <el-checkbox
              v-for="option in field.options"
              :key="option.value"
              :value="option.value"
            >
              {{ option.label }}
            </el-checkbox>
          </el-checkbox-group>
        </template>
        
        <template v-else-if="field.type === 'FILE'">
          <el-upload
            v-model:file-list="fileLists[field.id]"
            :action="uploadUrl"
            :multiple="field.multiple"
            :limit="field.multiple ? 10 : 1"
            :accept="field.accept || '*'"
            list-type="text"
            :on-success="handleUploadSuccess"
            :on-remove="handleRemove"
            :headers="uploadHeaders"
          >
            <el-button type="primary">
              <el-icon><Upload /></el-icon>
              上传文件
            </el-button>
            <template #tip>
              <div class="text-xs text-gray-500">
                {{ field.accept ? `支持格式：${field.accept}` : '支持所有格式' }}
                {{ field.maxSize ? `，单个文件不超过 ${field.maxSize}MB` : '' }}
              </div>
            </template>
          </el-upload>
        </template>
        
        <div v-if="field.placeholder && field.type !== 'SELECT' && field.type !== 'FILE'" class="text-xs text-gray-500 mt-1">
          {{ field.placeholder }}
        </div>
      </el-form-item>
    </div>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import type { FormInstance, FormRules, UploadFile, UploadProps } from 'element-plus'
import type { FormField } from '@/types'
import { getToken } from '@/utils/auth'

const props = defineProps<{
  fields: FormField[]
  initialData?: Record<string, any>
  disabled?: boolean
}>()

const emit = defineEmits<{
  (e: 'change', data: Record<string, any>): void
  (e: 'validate', valid: boolean): void
}>()

const formRef = ref<FormInstance>()
const formData = ref<Record<string, any>>({})
const fileLists = ref<Record<string, UploadFile[]>>({})

const uploadUrl = computed(() => '/api/public/upload')

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${getToken()}`
}))

const formRules = computed<FormRules>(() => {
  const rules: FormRules = {}
  
  props.fields.forEach(field => {
    const fieldRules: any[] = []
    
    if (field.required) {
      const message = `请${field.type === 'SELECT' || field.type === 'RADIO' || field.type === 'CHECKBOX' ? '选择' : '输入'}${field.label}`
      
      if (field.type === 'CHECKBOX') {
        fieldRules.push({ type: 'array', required: true, min: 1, message, trigger: 'change' })
      } else if (field.type === 'NUMBER') {
        fieldRules.push({ type: 'number', required: true, message, trigger: 'blur' })
      } else {
        fieldRules.push({ required: true, message, trigger: field.type === 'SELECT' || field.type === 'DATE' ? 'change' : 'blur' })
      }
    }
    
    if (field.minLength !== undefined) {
      fieldRules.push({ min: field.minLength, message: `最少${field.minLength}个字符`, trigger: 'blur' })
    }
    
    if (field.maxLength !== undefined) {
      fieldRules.push({ max: field.maxLength, message: `最多${field.maxLength}个字符`, trigger: 'blur' })
    }
    
    if (field.min !== undefined && field.type === 'NUMBER') {
      fieldRules.push({ type: 'number', min: field.min, message: `不能小于${field.min}`, trigger: 'blur' })
    }
    
    if (field.max !== undefined && field.type === 'NUMBER') {
      fieldRules.push({ type: 'number', max: field.max, message: `不能大于${field.max}`, trigger: 'blur' })
    }
    
    if (fieldRules.length > 0) {
      rules[field.id] = fieldRules
    }
  })
  
  return rules
})

const initFormData = () => {
  const data: Record<string, any> = {}
  const files: Record<string, UploadFile[]> = {}
  
  props.fields.forEach(field => {
    if (props.initialData && props.initialData[field.id] !== undefined) {
      data[field.id] = props.initialData[field.id]
      
      if (field.type === 'FILE' && props.initialData[field.id]) {
        const fileData = props.initialData[field.id]
        if (Array.isArray(fileData)) {
          files[field.id] = fileData.map(f => ({
            name: f.name,
            url: f.url,
            uid: f.uid || Date.now()
          }) as UploadFile)
        } else {
          files[field.id] = [{
            name: fileData.name,
            url: fileData.url,
            uid: fileData.uid || Date.now()
          } as UploadFile]
        }
      }
    } else {
      if (field.defaultValue !== undefined && field.defaultValue !== null) {
        data[field.id] = field.defaultValue
      } else {
        if (field.type === 'CHECKBOX') {
          data[field.id] = []
        } else if (field.type === 'NUMBER') {
          data[field.id] = undefined
        } else {
          data[field.id] = ''
        }
      }
    }
  })
  
  formData.value = data
  fileLists.value = files
}

const handleUploadSuccess: UploadProps['onSuccess'] = (response, file, fileList) => {
  if (response && response.success) {
    const fieldId = file.name
    if (!formData.value[fieldId]) {
      formData.value[fieldId] = []
    }
    formData.value[fieldId].push(response.data)
    emit('change', formData.value)
  }
}

const handleRemove: UploadProps['onRemove'] = (file, fileList) => {
  const fieldId = file.name
  if (formData.value[fieldId] && Array.isArray(formData.value[fieldId])) {
    const index = formData.value[fieldId].findIndex((f: any) => f.uid === file.uid)
    if (index > -1) {
      formData.value[fieldId].splice(index, 1)
      emit('change', formData.value)
    }
  }
}

const validate = async (): Promise<boolean> => {
  if (!formRef.value) return false
  
  try {
    await formRef.value.validate()
    emit('validate', true)
    return true
  } catch {
    emit('validate', false)
    return false
  }
}

const getData = (): Record<string, any> => {
  return { ...formData.value }
}

const resetFields = () => {
  formRef.value?.resetFields()
  initFormData()
}

watch(
  () => props.fields,
  () => {
    initFormData()
  },
  { deep: true, immediate: true }
)

watch(
  () => props.initialData,
  () => {
    initFormData()
  },
  { deep: true }
)

defineExpose({
  validate,
  getData,
  resetFields
})
</script>
