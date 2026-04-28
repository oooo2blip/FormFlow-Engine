<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-800">我的表单</h1>
      <div class="flex gap-2">
        <el-select
          v-model="searchStatus"
          placeholder="状态筛选"
          clearable
          style="width: 140px"
          @change="loadForms"
        >
          <el-option label="草稿" value="DRAFT" />
          <el-option label="待提交" value="PENDING" />
          <el-option label="审批中" value="IN_PROGRESS" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="已拒绝" value="REJECTED" />
          <el-option label="已取消" value="CANCELLED" />
        </el-select>
        
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 280px"
          @change="loadForms"
        />
        
        <el-button type="primary" @click="loadForms">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>
    
    <el-row :gutter="20" class="mb-4">
      <el-col :span="4">
        <el-card class="text-center cursor-pointer" :class="{ 'border-primary': activeStatus === '' }" @click="filterByStatus('')">
          <div class="text-3xl font-bold text-gray-800">{{ stats.total }}</div>
          <div class="text-sm text-gray-500 mt-1">全部</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="text-center cursor-pointer" :class="{ 'border-primary': activeStatus === 'DRAFT' }" @click="filterByStatus('DRAFT')">
          <div class="text-3xl font-bold text-gray-500">{{ stats.draft }}</div>
          <div class="text-sm text-gray-500 mt-1">草稿</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="text-center cursor-pointer" :class="{ 'border-primary': activeStatus === 'IN_PROGRESS' }" @click="filterByStatus('IN_PROGRESS')">
          <div class="text-3xl font-bold text-primary">{{ stats.inProgress }}</div>
          <div class="text-sm text-gray-500 mt-1">审批中</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="text-center cursor-pointer" :class="{ 'border-primary': activeStatus === 'COMPLETED' }" @click="filterByStatus('COMPLETED')">
          <div class="text-3xl font-bold text-success">{{ stats.completed }}</div>
          <div class="text-sm text-gray-500 mt-1">已完成</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="text-center cursor-pointer" :class="{ 'border-primary': activeStatus === 'REJECTED' }" @click="filterByStatus('REJECTED')">
          <div class="text-3xl font-bold text-danger">{{ stats.rejected }}</div>
          <div class="text-sm text-gray-500 mt-1">已拒绝</div>
        </el-card>
      </el-col>
      <el-col :span="4">
        <el-card class="text-center cursor-pointer" :class="{ 'border-primary': activeStatus === 'CANCELLED' }" @click="filterByStatus('CANCELLED')">
          <div class="text-3xl font-bold text-gray-400">{{ stats.cancelled }}</div>
          <div class="text-sm text-gray-500 mt-1">已取消</div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="shadow-sm">
      <template #header>
        <span class="text-gray-700 font-medium">表单列表</span>
      </template>
      
      <el-table :data="filteredForms" style="width: 100%" v-loading="loading" row-key="id">
        <el-table-column prop="instanceNo" label="单据编号" width="180" fixed />
        
        <el-table-column prop="title" label="标题" min-width="200" />
        
        <el-table-column prop="templateName" label="表单类型" width="150">
          <template #default="{ row }">
            <el-tag size="small">{{ row.template?.name || row.templateName }}</el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="currentNodeName" label="当前节点" width="150">
          <template #default="{ row }">
            <span v-if="row.status === 'IN_PROGRESS'" class="text-sm text-gray-600">
              {{ row.currentNodeName || '审批中' }}
            </span>
            <span v-else class="text-sm text-gray-400">-</span>
          </template>
        </el-table-column>
        
        <el-table-column prop="submittedAt" label="提交时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.submittedAt || row.createdAt) }}
          </template>
        </el-table-column>
        
        <el-table-column prop="completedAt" label="完成时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.completedAt) || '-' }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="primary" link @click="handleEdit(row)" v-if="row.status === 'DRAFT'">编辑</el-button>
            <el-button type="primary" link @click="handleSubmitDraft(row)" v-if="row.status === 'DRAFT'">提交</el-button>
            <el-button type="danger" link @click="handleCancel(row)" v-if="['PENDING', 'IN_PROGRESS'].includes(row.status)">撤销</el-button>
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
          @size-change="loadForms"
          @current-change="loadForms"
        />
      </div>
    </el-card>
    
    <el-dialog
      v-model="detailVisible"
      title="表单详情"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-if="selectedForm" class="space-y-4">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="单据编号">{{ selectedForm.instanceNo }}</el-descriptions-item>
          <el-descriptions-item label="表单类型">{{ selectedForm.template?.name || selectedForm.templateName }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(selectedForm.status)">
              {{ getStatusText(selectedForm.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="当前节点">
            {{ selectedForm.currentNodeName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ formatDate(selectedForm.submittedAt) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="完成时间">{{ formatDate(selectedForm.completedAt) || '-' }}</el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">表单内容</el-divider>
        
        <div class="bg-gray-50 p-4 rounded-lg">
          <DynamicFormRenderer
            :fields="selectedForm.template?.fields || []"
            :initial-data="selectedForm.formData"
            :disabled="true"
          />
        </div>
        
        <el-divider content-position="left">审批历史</el-divider>
        
        <el-timeline>
          <el-timeline-item
            v-for="(history, index) in approvalHistory"
            :key="index"
            :timestamp="formatDate(history.actionTime)"
            placement="top"
          >
            <el-card>
              <template #header>
                <div class="flex items-center justify-between">
                  <span>
                    <el-tag :type="getActionType(history.action)">
                      {{ getActionText(history.action) }}
                    </el-tag>
                    <span class="ml-2 text-gray-700">{{ history.approver?.realName || history.approver?.username }}</span>
                  </span>
                  <span class="text-sm text-gray-500">{{ history.nodeName }}</span>
                </div>
              </template>
              <p class="text-gray-600">{{ history.comment || '无审批意见' }}</p>
            </el-card>
          </el-timeline-item>
          
          <el-timeline-item
            v-if="approvalHistory.length === 0"
            :type="'warning'"
          >
            <span class="text-gray-500">暂无审批历史</span>
          </el-timeline-item>
        </el-timeline>
      </div>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleEdit(selectedForm!)" v-if="selectedForm?.status === 'DRAFT'">
          编辑草稿
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import type { FormInstance, FormTemplate, ApprovalHistory } from '@/types'
import DynamicFormRenderer from '@/components/form/DynamicFormRenderer.vue'
import dayjs from 'dayjs'

const router = useRouter()

const loading = ref(false)
const detailVisible = ref(false)
const searchStatus = ref('')
const dateRange = ref<[string, string]>()
const activeStatus = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const selectedForm = ref<FormInstance | null>(null)
const approvalHistory = ref<ApprovalHistory[]>([])

interface FormInstance {
  id: number
  instanceNo: string
  title?: string
  templateName?: string
  template?: FormTemplate
  formData?: Record<string, any>
  status: string
  currentNodeName?: string
  submittedAt?: string
  completedAt?: string
  createdAt: string
}

const forms = ref<FormInstance[]>([])

const stats = reactive({
  total: 0,
  draft: 0,
  inProgress: 0,
  completed: 0,
  rejected: 0,
  cancelled: 0
})

const filteredForms = computed(() => {
  let result = forms.value
  
  if (activeStatus.value) {
    result = result.filter(f => f.status === activeStatus.value)
  }
  
  if (searchStatus.value) {
    result = result.filter(f => f.status === searchStatus.value)
  }
  
  return result
})

const formatDate = (date?: string) => {
  if (!date) return ''
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const getStatusType = (status: string): string => {
  const map: Record<string, string> = {
    DRAFT: 'info',
    PENDING: 'warning',
    IN_PROGRESS: 'primary',
    COMPLETED: 'success',
    REJECTED: 'danger',
    CANCELLED: 'info'
  }
  return map[status] || 'info'
}

const getStatusText = (status: string): string => {
  const map: Record<string, string> = {
    DRAFT: '草稿',
    PENDING: '待提交',
    IN_PROGRESS: '审批中',
    COMPLETED: '已完成',
    REJECTED: '已拒绝',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const getActionType = (action: string): string => {
  const map: Record<string, string> = {
    APPROVE: 'success',
    REJECT: 'danger',
    TRANSFER: 'warning',
    RETURN: 'info'
  }
  return map[action] || 'info'
}

const getActionText = (action: string): string => {
  const map: Record<string, string> = {
    APPROVE: '通过',
    REJECT: '拒绝',
    TRANSFER: '转办',
    RETURN: '退回'
  }
  return map[action] || action
}

const filterByStatus = (status: string) => {
  activeStatus.value = status
}

const loadForms = () => {
  loading.value = true
  
  forms.value = [
    {
      id: 1,
      instanceNo: 'FF20240428103000000001',
      title: '采购申请单-办公电脑',
      templateName: '采购申请单',
      status: 'IN_PROGRESS',
      currentNodeName: '部门主管审批',
      submittedAt: '2024-04-28T10:30:00',
      createdAt: '2024-04-28T10:25:00'
    },
    {
      id: 2,
      instanceNo: 'FF20240427142000000002',
      title: '差旅费报销单-北京出差',
      templateName: '差旅费报销单',
      status: 'COMPLETED',
      submittedAt: '2024-04-27T14:20:00',
      completedAt: '2024-04-28T09:15:00',
      createdAt: '2024-04-27T14:00:00'
    },
    {
      id: 3,
      instanceNo: 'FF20240426164500000003',
      title: '请假申请单-年假5天',
      templateName: '请假申请单',
      status: 'REJECTED',
      submittedAt: '2024-04-26T16:45:00',
      completedAt: '2024-04-26T17:30:00',
      createdAt: '2024-04-26T16:30:00'
    },
    {
      id: 4,
      instanceNo: 'FF20240425091500000004',
      title: '采购申请单-办公用品',
      templateName: '采购申请单',
      status: 'DRAFT',
      createdAt: '2024-04-25T09:15:00'
    },
    {
      id: 5,
      instanceNo: 'FF20240424110000000005',
      title: '办公用品领用单',
      templateName: '办公用品领用单',
      status: 'CANCELLED',
      submittedAt: '2024-04-24T11:00:00',
      completedAt: '2024-04-24T11:30:00',
      createdAt: '2024-04-24T10:45:00'
    }
  ]
  
  stats.total = forms.value.length
  stats.draft = forms.value.filter(f => f.status === 'DRAFT').length
  stats.inProgress = forms.value.filter(f => f.status === 'IN_PROGRESS').length
  stats.completed = forms.value.filter(f => f.status === 'COMPLETED').length
  stats.rejected = forms.value.filter(f => f.status === 'REJECTED').length
  stats.cancelled = forms.value.filter(f => f.status === 'CANCELLED').length
  
  total.value = filteredForms.value.length
  loading.value = false
}

const handleView = (form: FormInstance) => {
  selectedForm.value = {
    ...form,
    formData: {
      itemName: '办公电脑',
      quantity: 5,
      unitPrice: 5000,
      totalAmount: 25000,
      urgency: 'normal'
    },
    template: {
      id: 1,
      name: form.templateName || '采购申请单',
      code: 'PURCHASE_001',
      fields: [
        { id: 'f1', fieldName: 'itemName', label: '物品名称', type: 'TEXT', required: true },
        { id: 'f2', fieldName: 'quantity', label: '数量', type: 'NUMBER', required: true },
        { id: 'f3', fieldName: 'unitPrice', label: '单价', type: 'NUMBER', required: true },
        { id: 'f4', fieldName: 'totalAmount', label: '总金额', type: 'NUMBER', required: true },
        { id: 'f5', fieldName: 'urgency', label: '紧急程度', type: 'SELECT', required: true, options: [
          { label: '紧急', value: 'urgent' },
          { label: '一般', value: 'normal' },
          { label: '低', value: 'low' }
        ]}
      ],
      version: 1,
      isEnabled: true,
      isPublished: true,
      createdAt: '2024-04-01T00:00:00',
      updatedAt: '2024-04-01T00:00:00'
    }
  }
  
  approvalHistory.value = [
    {
      id: 1,
      workflowInstanceId: 1,
      nodeId: 100,
      nodeName: '提交申请',
      approver: { id: 3, username: 'user', realName: '李员工' } as any,
      action: 'APPROVE' as any,
      comment: '申请采购5台办公电脑',
      actionTime: '2024-04-28T10:30:00',
      sequence: 1
    }
  ]
  
  detailVisible.value = true
}

const handleEdit = (form: FormInstance) => {
  if (form.status !== 'DRAFT') {
    ElMessage.warning('只能编辑草稿状态的表单')
    return
  }
  
  if (form.template?.id) {
    router.push(`/form-submit/${form.template.id}`)
  }
}

const handleSubmitDraft = (form: FormInstance) => {
  ElMessageBox.confirm('确定要提交此草稿吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    form.status = 'IN_PROGRESS'
    form.submittedAt = dayjs().toISOString()
    ElMessage.success('提交成功')
  }).catch(() => {})
}

const handleCancel = (form: FormInstance) => {
  ElMessageBox.confirm('确定要撤销此表单吗？撤销后将无法继续审批流程。', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    form.status = 'CANCELLED'
    ElMessage.success('撤销成功')
  }).catch(() => {})
}

onMounted(() => {
  loadForms()
})
</script>
