<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-800">流程定义管理</h1>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        新建流程
      </el-button>
    </div>
    
    <el-card class="shadow-sm">
      <template #header>
        <div class="flex items-center justify-between">
          <span class="text-gray-700 font-medium">流程列表</span>
          <div class="flex gap-2">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索流程名称"
              clearable
              style="width: 200px"
              @clear="loadDefinitions"
              @keyup.enter="searchDefinitions"
            >
              <template #append>
                <el-button :icon="Search" @click="searchDefinitions" />
              </template>
            </el-input>
          </div>
        </div>
      </template>
      
      <el-table :data="filteredDefinitions" style="width: 100%" v-loading="loading">
        <el-table-column prop="name" label="流程名称" width="200" />
        
        <el-table-column prop="code" label="流程编码" width="150" />
        
        <el-table-column prop="description" label="描述" min-width="200" />
        
        <el-table-column prop="nodeCount" label="节点数" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.nodes?.length || 0 }}</el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="version" label="版本" width="100">
          <template #default="{ row }">
            <span class="text-sm text-gray-600">v{{ row.version }}</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="isEnabled" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isEnabled ? 'success' : 'danger'" size="small">
              {{ row.isEnabled ? '已启用' : '已禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="updatedAt" label="更新时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.updatedAt) }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDesign(row)">设计</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="primary" link @click="handleView(row)">预览</el-button>
            <el-button
              :type="row.isEnabled ? 'danger' : 'success'"
              link
              @click="handleToggleStatus(row)"
            >
              {{ row.isEnabled ? '禁用' : '启用' }}
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="mt-4 flex justify-end">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadDefinitions"
          @current-change="loadDefinitions"
        />
      </div>
    </el-card>
    
    <el-dialog
      v-model="editDialogVisible"
      :title="isEdit ? '编辑流程定义' : '新建流程定义'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="workflowFormRef"
        :model="workflowForm"
        :rules="workflowRules"
        label-width="100px"
      >
        <el-form-item label="流程名称" prop="name">
          <el-input v-model="workflowForm.name" placeholder="请输入流程名称" />
        </el-form-item>
        
        <el-form-item label="流程编码" prop="code">
          <el-input v-model="workflowForm.code" placeholder="请输入流程编码（英文）" :disabled="isEdit" />
        </el-form-item>
        
        <el-form-item label="状态" prop="isEnabled">
          <el-switch
            v-model="workflowForm.isEnabled"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="workflowForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入流程描述（可选）"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <el-dialog
      v-model="previewVisible"
      :title="`流程预览：${selectedDefinition?.name}`"
      width="800px"
      :close-on-click-modal="false"
    >
      <div class="space-y-4" v-if="selectedDefinition">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="流程编码">{{ selectedDefinition.code }}</el-descriptions-item>
          <el-descriptions-item label="版本">v{{ selectedDefinition.version }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="selectedDefinition.isEnabled ? 'success' : 'danger'" size="small">
              {{ selectedDefinition.isEnabled ? '已启用' : '已禁用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="节点数">{{ selectedDefinition.nodes?.length || 0 }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">
            {{ selectedDefinition.description || '无' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">流程节点</el-divider>
        
        <div class="bg-gray-50 p-4 rounded-lg">
          <el-timeline v-if="selectedDefinition.nodes?.length">
            <el-timeline-item
              v-for="(node, index) in selectedDefinition.nodes"
              :key="node.id"
              :type="getNodeTimelineType(node.type)"
              placement="top"
            >
              <el-card>
                <template #header>
                  <div class="flex items-center justify-between">
                    <span class="font-medium">
                      <el-icon class="mr-1"><component :is="getNodeIcon(node.type)" /></el-icon>
                      {{ node.name }}
                    </span>
                    <el-tag :type="getNodeTagType(node.type)" size="small">
                      {{ getNodeTypeText(node.type) }}
                    </el-tag>
                  </div>
                </template>
                <div class="space-y-1 text-sm text-gray-600">
                  <p v-if="node.assigneeType">审批人类型：{{ getAssigneeTypeText(node.assigneeType) }}</p>
                  <p v-if="node.conditions?.length">
                    条件：{{ formatConditions(node.conditions) }}
                  </p>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="该流程暂无节点定义" :image-size="60" />
        </div>
      </div>
      
      <template #footer>
        <el-button @click="previewVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleDesign(selectedDefinition!)">
          进入设计器
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import type { FormInstance, FormRules } from 'element-plus'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Search, Edit, Delete, View, VideoPlay, User, Share, CircleClose, Folder } from '@element-plus/icons-vue'
import type { WorkflowDefinition } from '@/types'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const editDialogVisible = ref(false)
const previewVisible = ref(false)
const isEdit = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const workflowFormRef = ref<FormInstance>()
const selectedDefinition = ref<WorkflowDefinition | null>(null)

const definitions = ref<WorkflowDefinition[]>([])

const filteredDefinitions = computed(() => {
  if (!searchKeyword.value) return definitions.value
  
  return definitions.value.filter(d => 
    d.name.includes(searchKeyword.value) ||
    d.code?.includes(searchKeyword.value) ||
    d.description?.includes(searchKeyword.value)
  )
})

const workflowForm = reactive({
  id: null as number | null,
  name: '',
  code: '',
  description: '',
  isEnabled: true
})

const workflowRules: FormRules = {
  name: [
    { required: true, message: '请输入流程名称', trigger: 'blur' },
    { min: 1, max: 100, message: '名称长度必须在 1-100 个字符之间', trigger: 'blur' }
  ],
  code: [
    { required: true, message: '请输入流程编码', trigger: 'blur' },
    { min: 1, max: 50, message: '编码长度必须在 1-50 个字符之间', trigger: 'blur' }
  ]
}

const formatDate = (date?: string) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const getNodeTimelineType = (type?: string): string => {
  const map: Record<string, string> = {
    START: 'success',
    APPROVAL: 'primary',
    CONDITION: 'warning',
    END: 'danger'
  }
  return map[type || ''] || 'info'
}

const getNodeTagType = (type?: string): string => {
  const map: Record<string, string> = {
    START: 'success',
    APPROVAL: 'primary',
    CONDITION: 'warning',
    END: 'danger'
  }
  return map[type || ''] || 'info'
}

const getNodeIcon = (type?: string): string => {
  const map: Record<string, string> = {
    START: 'VideoPlay',
    APPROVAL: 'User',
    CONDITION: 'Share',
    END: 'CircleClose'
  }
  return map[type || ''] || 'Document'
}

const getNodeTypeText = (type?: string): string => {
  const map: Record<string, string> = {
    START: '开始节点',
    APPROVAL: '审批节点',
    CONDITION: '条件节点',
    END: '结束节点'
  }
  return map[type || ''] || type || ''
}

const getAssigneeTypeText = (type?: string): string => {
  const map: Record<string, string> = {
    USER: '指定用户',
    ROLE: '指定角色',
    DEPARTMENT_HEAD: '部门主管'
  }
  return map[type || ''] || type || ''
}

const formatConditions = (conditions: any[]): string => {
  return conditions.map(c => {
    const fieldMap: Record<string, string> = {
      amount: '金额',
      days: '天数',
      type: '类型'
    }
    const field = fieldMap[c.fieldId] || c.fieldId
    return `${field} ${c.operator} ${c.value}`
  }).join('; ')
}

const loadDefinitions = () => {
  loading.value = true
  
  definitions.value = [
    {
      id: 1,
      name: '采购审批流程',
      code: 'PURCHASE_APPROVAL',
      description: '采购申请单的审批流程，金额大于10000元需总经理审批',
      nodes: [
        { id: '1', type: 'START', name: '开始' },
        { id: '2', type: 'APPROVAL', name: '部门主管审批', assigneeType: 'DEPARTMENT_HEAD' },
        { id: '3', type: 'CONDITION', name: '金额判断', conditions: [{ fieldId: 'amount', operator: '>', value: 10000 }] },
        { id: '4', type: 'APPROVAL', name: '总经理审批', assigneeType: 'USER', assigneeId: 1 },
        { id: '5', type: 'END', name: '结束' }
      ],
      edges: [],
      version: 2,
      isEnabled: true,
      createdAt: '2024-04-01T00:00:00',
      updatedAt: '2024-04-15T10:30:00'
    },
    {
      id: 2,
      name: '差旅费报销流程',
      code: 'EXPENSE_APPROVAL',
      description: '差旅费报销的审批流程',
      nodes: [
        { id: '1', type: 'START', name: '开始' },
        { id: '2', type: 'APPROVAL', name: '部门主管审批', assigneeType: 'DEPARTMENT_HEAD' },
        { id: '3', type: 'APPROVAL', name: '财务审核', assigneeType: 'ROLE', assigneeRole: 'ROLE_APPROVER' },
        { id: '4', type: 'END', name: '结束' }
      ],
      edges: [],
      version: 1,
      isEnabled: true,
      createdAt: '2024-04-05T09:00:00',
      updatedAt: '2024-04-05T09:00:00'
    },
    {
      id: 3,
      name: '请假审批流程',
      code: 'LEAVE_APPROVAL',
      description: '员工请假审批流程，超过3天需人事审批',
      nodes: [
        { id: '1', type: 'START', name: '开始' },
        { id: '2', type: 'APPROVAL', name: '部门主管审批', assigneeType: 'DEPARTMENT_HEAD' },
        { id: '3', type: 'CONDITION', name: '天数判断', conditions: [{ fieldId: 'days', operator: '>', value: 3 }] },
        { id: '4', type: 'APPROVAL', name: '人事审批', assigneeType: 'USER', assigneeId: 5 },
        { id: '5', type: 'END', name: '结束' }
      ],
      edges: [],
      version: 1,
      isEnabled: false,
      createdAt: '2024-04-10T14:00:00',
      updatedAt: '2024-04-12T16:30:00'
    }
  ]
  
  total.value = filteredDefinitions.value.length
  loading.value = false
}

const searchDefinitions = () => {
}

const resetForm = () => {
  workflowForm.id = null
  workflowForm.name = ''
  workflowForm.code = ''
  workflowForm.description = ''
  workflowForm.isEnabled = true
  
  workflowFormRef.value?.resetFields()
}

const handleCreate = () => {
  isEdit.value = false
  resetForm()
  editDialogVisible.value = true
}

const handleEdit = (row: WorkflowDefinition) => {
  isEdit.value = true
  resetForm()
  
  workflowForm.id = row.id
  workflowForm.name = row.name
  workflowForm.code = row.code
  workflowForm.description = row.description || ''
  workflowForm.isEnabled = row.isEnabled !== false
  
  editDialogVisible.value = true
}

const handleDesign = (row: WorkflowDefinition) => {
  if (row.id) {
    router.push(`/workflow-definitions/${row.id}/edit`)
  }
}

const handleView = (row: WorkflowDefinition) => {
  selectedDefinition.value = row
  previewVisible.value = true
}

const handleToggleStatus = (row: WorkflowDefinition) => {
  const action = row.isEnabled ? '禁用' : '启用'
  ElMessageBox.confirm(`确定要${action}流程 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    row.isEnabled = !row.isEnabled
    ElMessage.success(`${action}成功`)
  }).catch(() => {})
}

const handleDelete = (row: WorkflowDefinition) => {
  ElMessageBox.confirm(`确定要删除流程 "${row.name}" 吗？删除后无法恢复。`, '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    const index = definitions.value.findIndex(d => d.id === row.id)
    if (index > -1) {
      definitions.value.splice(index, 1)
    }
    ElMessage.success('删除成功')
  }).catch(() => {})
}

const handleSubmit = async () => {
  if (!workflowFormRef.value) return
  
  await workflowFormRef.value.validate(async (valid) => {
    if (valid) {
      if (isEdit.value) {
        const index = definitions.value.findIndex(d => d.id === workflowForm.id)
        if (index > -1) {
          definitions.value[index] = {
            ...definitions.value[index],
            name: workflowForm.name,
            description: workflowForm.description,
            isEnabled: workflowForm.isEnabled,
            updatedAt: dayjs().toISOString()
          }
        }
        ElMessage.success('更新成功')
      } else {
        const newDefinition: WorkflowDefinition = {
          id: definitions.value.length + 1,
          name: workflowForm.name,
          code: workflowForm.code,
          description: workflowForm.description,
          nodes: [
            { id: '1', type: 'START', name: '开始' },
            { id: '2', type: 'END', name: '结束' }
          ],
          edges: [],
          version: 1,
          isEnabled: workflowForm.isEnabled,
          createdAt: dayjs().toISOString(),
          updatedAt: dayjs().toISOString()
        }
        definitions.value.unshift(newDefinition)
        ElMessage.success('创建成功')
      }
      
      editDialogVisible.value = false
    }
  })
}

onMounted(() => {
  loadDefinitions()
})
</script>
