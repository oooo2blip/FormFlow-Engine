<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-800">任务中心</h1>
      <el-badge :value="pendingCount" class="item">
        <el-button type="primary" @click="refresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </el-badge>
    </div>
    
    <el-card class="shadow-sm">
      <el-tabs v-model="activeTab" type="border-card">
        <el-tab-pane label="待我审批" name="pending">
          <el-table :data="pendingTasks" style="width: 100%" v-loading="loading">
            <el-table-column prop="taskNo" label="任务编号" width="180" />
            <el-table-column prop="nodeName" label="任务名称" />
            <el-table-column prop="submitter" label="提交人" width="100">
              <template #default="{ row }">
                {{ row.submitter?.realName || row.submitter?.username }}
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="创建时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.createdAt) }}
              </template>
            </el-table-column>
            <el-table-column prop="priority" label="优先级" width="100">
              <template #default="{ row }">
                <el-tag :type="getPriorityType(row.priority)">
                  {{ getPriorityText(row.priority) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button type="primary" link @click="handleViewTask(row)">处理</el-button>
                <el-button type="primary" link @click="handleClaim(row)" v-if="!row.assignee">认领</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <div class="mt-4 flex justify-end">
            <el-pagination
              v-model:current-page="pendingPage"
              v-model:page-size="pendingPageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="pendingTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadPendingTasks"
              @current-change="loadPendingTasks"
            />
          </div>
        </el-tab-pane>
        
        <el-tab-pane label="我已审批" name="completed">
          <el-table :data="completedTasks" style="width: 100%" v-loading="loading">
            <el-table-column prop="taskNo" label="任务编号" width="180" />
            <el-table-column prop="nodeName" label="任务名称" />
            <el-table-column prop="submitter" label="提交人" width="100">
              <template #default="{ row }">
                {{ row.submitter?.realName || row.submitter?.username }}
              </template>
            </el-table-column>
            <el-table-column prop="action" label="审批结果" width="100">
              <template #default="{ row }">
                <el-tag :type="getActionType(row.action)">
                  {{ getActionText(row.action) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="completeTime" label="审批时间" width="180">
              <template #default="{ row }">
                {{ formatDate(row.completeTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="comment" label="审批意见" min-width="200">
              <template #default="{ row }">
                {{ row.comment || '无' }}
              </template>
            </el-table-column>
          </el-table>
          
          <div class="mt-4 flex justify-end">
            <el-pagination
              v-model:current-page="completedPage"
              v-model:page-size="completedPageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="completedTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="loadCompletedTasks"
              @current-change="loadCompletedTasks"
            />
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
    
    <el-dialog
      v-model="taskDialogVisible"
      title="审批任务"
      width="800px"
      :close-on-click-modal="false"
    >
      <div v-if="currentTask" class="space-y-6">
        <el-descriptions :column="3" border>
          <el-descriptions-item label="任务编号">{{ currentTask.taskNo }}</el-descriptions-item>
          <el-descriptions-item label="任务名称">{{ currentTask.nodeName }}</el-descriptions-item>
          <el-descriptions-item label="优先级">
            <el-tag :type="getPriorityType(currentTask.priority)">
              {{ getPriorityText(currentTask.priority) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="提交人">
            {{ currentTask.submitter?.realName || currentTask.submitter?.username }}
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ formatDate(currentTask.createdAt) }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag type="warning">待审批</el-tag>
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider content-position="left">表单详情</el-divider>
        
        <div class="bg-gray-50 p-4 rounded-lg">
          <DynamicFormRenderer
            :fields="currentFormFields"
            :initial-data="currentFormData"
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
        </el-timeline>
        
        <el-divider content-position="left">审批操作</el-divider>
        
        <el-form :model="approvalForm" label-position="top">
          <el-form-item label="审批意见">
            <el-input
              v-model="approvalForm.comment"
              type="textarea"
              :rows="3"
              placeholder="请输入审批意见（可选）"
            />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="taskDialogVisible = false">取消</el-button>
        <el-button type="success" @click="handleApprove">
          <el-icon><Check /></el-icon>
          通过
        </el-button>
        <el-button type="danger" @click="handleReject">
          <el-icon><Close /></el-icon>
          拒绝
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Check, Close } from '@element-plus/icons-vue'
import type { WorkflowTask, ApprovalHistory, FormField } from '@/types'
import DynamicFormRenderer from '@/components/form/DynamicFormRenderer.vue'
import dayjs from 'dayjs'

const router = useRouter()

const activeTab = ref('pending')
const loading = ref(false)

const pendingTasks = ref<WorkflowTask[]>([])
const pendingPage = ref(1)
const pendingPageSize = ref(10)
const pendingTotal = ref(0)

const completedTasks = ref<WorkflowTask[]>([])
const completedPage = ref(1)
const completedPageSize = ref(10)
const completedTotal = ref(0)

const pendingCount = ref(0)

const taskDialogVisible = ref(false)
const currentTask = ref<WorkflowTask | null>(null)
const currentFormFields = ref<FormField[]>([])
const currentFormData = ref<Record<string, any>>({})
const approvalHistory = ref<ApprovalHistory[]>([])

const approvalForm = reactive({
  comment: ''
})

const formatDate = (date: string) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

const getPriorityType = (priority: number): string => {
  if (priority >= 2) return 'danger'
  if (priority >= 1) return 'warning'
  return 'info'
}

const getPriorityText = (priority: number): string => {
  if (priority >= 2) return '紧急'
  if (priority >= 1) return '一般'
  return '低'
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

const refresh = () => {
  loadPendingTasks()
  loadCompletedTasks()
  loadPendingCount()
}

const loadPendingCount = () => {
  pendingCount.value = 3
}

const loadPendingTasks = () => {
  loading.value = true
  
  pendingTasks.value = [
    {
      id: 1,
      taskNo: 'TK20240428103000000001',
      workflowInstanceId: 1,
      nodeId: 101,
      nodeName: '部门主管审批',
      nodeType: 'APPROVAL',
      assignee: { id: 2, username: 'approver', realName: '张主管', roles: ['ROLE_APPROVER'] } as any,
      submitter: { id: 3, username: 'user', realName: '李员工', roles: ['ROLE_USER'] } as any,
      status: 'PENDING' as any,
      priority: 1,
      createdAt: '2024-04-28T10:30:00'
    },
    {
      id: 2,
      taskNo: 'TK20240427164500000002',
      workflowInstanceId: 2,
      nodeId: 102,
      nodeName: '财务审批',
      nodeType: 'APPROVAL',
      assignee: null,
      submitter: { id: 4, username: 'user2', realName: '王员工', roles: ['ROLE_USER'] } as any,
      status: 'PENDING' as any,
      priority: 2,
      createdAt: '2024-04-27T16:45:00'
    },
    {
      id: 3,
      taskNo: 'TK20240426142000000003',
      workflowInstanceId: 3,
      nodeId: 101,
      nodeName: '部门主管审批',
      nodeType: 'APPROVAL',
      assignee: { id: 2, username: 'approver', realName: '张主管', roles: ['ROLE_APPROVER'] } as any,
      submitter: { id: 5, username: 'user3', realName: '赵员工', roles: ['ROLE_USER'] } as any,
      status: 'PENDING' as any,
      priority: 0,
      createdAt: '2024-04-26T14:20:00'
    }
  ]
  
  pendingTotal.value = pendingTasks.value.length
  loading.value = false
}

const loadCompletedTasks = () => {
  loading.value = true
  
  completedTasks.value = [
    {
      id: 4,
      taskNo: 'TK20240425091500000004',
      workflowInstanceId: 4,
      nodeId: 101,
      nodeName: '部门主管审批',
      nodeType: 'APPROVAL',
      assignee: { id: 2, username: 'approver', realName: '张主管', roles: ['ROLE_APPROVER'] } as any,
      submitter: { id: 3, username: 'user', realName: '李员工', roles: ['ROLE_USER'] } as any,
      status: 'COMPLETED' as any,
      action: 'APPROVE' as any,
      comment: '同意采购',
      completeTime: '2024-04-25T10:00:00',
      priority: 0,
      createdAt: '2024-04-25T09:15:00'
    },
    {
      id: 5,
      taskNo: 'TK20240424153000000005',
      workflowInstanceId: 5,
      nodeId: 102,
      nodeName: '财务审批',
      nodeType: 'APPROVAL',
      assignee: { id: 2, username: 'approver', realName: '张主管', roles: ['ROLE_APPROVER'] } as any,
      submitter: { id: 6, username: 'user4', realName: '钱员工', roles: ['ROLE_USER'] } as any,
      status: 'COMPLETED' as any,
      action: 'REJECT' as any,
      comment: '金额超出预算，请重新审批',
      completeTime: '2024-04-24T16:00:00',
      priority: 1,
      createdAt: '2024-04-24T15:30:00'
    }
  ]
  
  completedTotal.value = completedTasks.value.length
  loading.value = false
}

const handleViewTask = (task: WorkflowTask) => {
  currentTask.value = task
  approvalForm.comment = ''
  
  currentFormFields.value = [
    { id: 'itemName', fieldName: 'itemName', label: '物品名称', type: 'TEXT', required: true },
    { id: 'quantity', fieldName: 'quantity', label: '数量', type: 'NUMBER', required: true },
    { id: 'amount', fieldName: 'amount', label: '预估金额', type: 'NUMBER', required: true },
    { id: 'urgency', fieldName: 'urgency', label: '紧急程度', type: 'SELECT', required: true, options: [
      { label: '紧急', value: 'urgent' },
      { label: '一般', value: 'normal' },
      { label: '低', value: 'low' }
    ]},
    { id: 'reason', fieldName: 'reason', label: '采购原因', type: 'TEXT', required: false }
  ]
  
  currentFormData.value = {
    itemName: '办公电脑',
    quantity: 5,
    amount: 25000,
    urgency: 'normal',
    reason: '部门新员工入职需要'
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
  
  taskDialogVisible.value = true
}

const handleClaim = (task: WorkflowTask) => {
  ElMessageBox.confirm('确定要认领此任务吗？认领后其他审批人将无法处理。', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('认领成功')
    loadPendingTasks()
  }).catch(() => {})
}

const handleApprove = () => {
  ElMessageBox.confirm('确定要通过此审批吗？', '确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    ElMessage.success('审批通过')
    taskDialogVisible.value = false
    loadPendingTasks()
    loadCompletedTasks()
    loadPendingCount()
  }).catch(() => {})
}

const handleReject = () => {
  if (!approvalForm.comment) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  ElMessageBox.confirm('确定要拒绝此审批吗？', '确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('审批拒绝')
    taskDialogVisible.value = false
    loadPendingTasks()
    loadCompletedTasks()
    loadPendingCount()
  }).catch(() => {})
}

onMounted(() => {
  loadPendingTasks()
  loadPendingCount()
})
</script>
