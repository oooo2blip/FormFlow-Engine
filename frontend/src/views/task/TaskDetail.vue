<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-4">
        <el-button link @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          返回
        </el-button>
        <div>
          <h1 class="text-2xl font-bold text-gray-800">审批详情</h1>
          <p class="text-sm text-gray-500">{{ task?.taskNo }}</p>
        </div>
      </div>
      <div class="flex gap-2" v-if="task?.status === 'PENDING'">
        <el-button type="success" size="large" @click="handleApprove">
          <el-icon><Check /></el-icon>
          通过
        </el-button>
        <el-button type="danger" size="large" @click="handleReject">
          <el-icon><Close /></el-icon>
          拒绝
        </el-button>
      </div>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="shadow-sm">
          <template #header>
            <span class="text-gray-700 font-medium">表单内容</span>
          </template>
          
          <div class="bg-gray-50 p-4 rounded-lg">
            <DynamicFormRenderer
              :fields="formFields"
              :initial-data="formData"
              :disabled="true"
            />
          </div>
        </el-card>
        
        <el-card class="shadow-sm mt-6">
          <template #header>
            <span class="text-gray-700 font-medium">审批历史</span>
          </template>
          
          <el-timeline>
            <el-timeline-item
              v-for="(history, index) in approvalHistory"
              :key="index"
              :timestamp="formatDate(history.actionTime)"
              placement="top"
              :type="getTimelineType(history.action)"
            >
              <el-card>
                <template #header>
                  <div class="flex items-center justify-between">
                    <span>
                      <el-tag :type="getActionType(history.action)" size="small">
                        {{ getActionText(history.action) }}
                      </el-tag>
                      <span class="ml-2 text-gray-700 font-medium">
                        {{ history.approver?.realName || history.approver?.username }}
                      </span>
                    </span>
                    <span class="text-sm text-gray-500">{{ history.nodeName }}</span>
                  </div>
                </template>
                <p class="text-gray-600">{{ history.comment || '无审批意见' }}</p>
              </el-card>
            </el-timeline-item>
            
            <el-timeline-item
              v-if="approvalHistory.length === 0"
              type="warning"
            >
              <span class="text-gray-500">暂无审批历史</span>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="shadow-sm">
          <template #header>
            <span class="text-gray-700 font-medium">任务信息</span>
          </template>
          
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="任务编号">{{ task?.taskNo }}</el-descriptions-item>
            <el-descriptions-item label="节点名称">{{ task?.nodeName }}</el-descriptions-item>
            <el-descriptions-item label="提交人">
              {{ task?.submitter?.realName || task?.submitter?.username }}
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusType(task?.status || '')" size="small">
                {{ getStatusText(task?.status || '') }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="创建时间">
              {{ formatDate(task?.createdAt) }}
            </el-descriptions-item>
            <el-descriptions-item label="认领时间">
              {{ formatDate(task?.claimTime) || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="完成时间">
              {{ formatDate(task?.completeTime) || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
        
        <el-card class="shadow-sm mt-6">
          <template #header>
            <span class="text-gray-700 font-medium">流程进度</span>
          </template>
          
          <el-steps
            :active="currentStep"
            direction="vertical"
            align-center
          >
            <el-step
              v-for="(node, index) in workflowNodes"
              :key="index"
              :title="node.name"
              :description="getNodeDescription(node, index)"
              :status="getStepStatus(index)"
            />
          </el-steps>
        </el-card>
        
        <el-card class="shadow-sm mt-6" v-if="task?.status === 'PENDING'">
          <template #header>
            <span class="text-gray-700 font-medium">审批操作</span>
          </template>
          
          <el-form label-position="top">
            <el-form-item label="审批意见">
              <el-input
                v-model="approvalComment"
                type="textarea"
                :rows="4"
                placeholder="请输入审批意见（可选）"
              />
            </el-form-item>
            
            <el-form-item>
              <el-button type="success" class="w-full" @click="handleApprove">
                <el-icon><Check /></el-icon>
                审批通过
              </el-button>
            </el-form-item>
            
            <el-form-item>
              <el-button type="danger" class="w-full" @click="handleReject">
                <el-icon><Close /></el-icon>
                审批拒绝
              </el-button>
            </el-form-item>
            
            <el-divider content-position="left">其他操作</el-divider>
            
            <el-form-item label="转办给">
              <el-select
                v-model="transferTarget"
                placeholder="请选择要转办的用户"
                clearable
                filterable
                style="width: 100%"
              >
                <el-option label="张主管" :value="2" />
                <el-option label="王审批" :value="4" />
              </el-select>
            </el-form-item>
            
            <el-form-item>
              <el-button type="warning" class="w-full" @click="handleTransfer" :disabled="!transferTarget">
                <el-icon><Share /></el-icon>
                转办
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog
      v-model="approveDialogVisible"
      title="确认审批"
      width="400px"
    >
      <div class="space-y-3">
        <p class="text-gray-700">确定要<span class="text-success font-medium">通过</span>此审批吗？</p>
        <el-input
          v-model="approveDialogComment"
          type="textarea"
          :rows="3"
          placeholder="请输入审批意见（可选）"
        />
      </div>
      
      <template #footer>
        <el-button @click="approveDialogVisible = false">取消</el-button>
        <el-button type="success" @click="doApprove">确认通过</el-button>
      </template>
    </el-dialog>
    
    <el-dialog
      v-model="rejectDialogVisible"
      title="拒绝审批"
      width="400px"
    >
      <div class="space-y-3">
        <p class="text-gray-700">确定要<span class="text-danger font-medium">拒绝</span>此审批吗？</p>
        <el-form label-position="top">
          <el-form-item label="拒绝原因">
            <el-input
              v-model="rejectDialogComment"
              type="textarea"
              :rows="3"
              placeholder="请输入拒绝原因（必填）"
            />
          </el-form-item>
        </el-form>
      </div>
      
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="doReject" :disabled="!rejectDialogComment">确认拒绝</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Check, Close, Share } from '@element-plus/icons-vue'
import type { WorkflowTask, ApprovalHistory, FormField } from '@/types'
import DynamicFormRenderer from '@/components/form/DynamicFormRenderer.vue'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()

const taskId = computed(() => route.params.taskId ? Number(route.params.taskId) : null)

const task = ref<WorkflowTask | null>(null)
const formFields = ref<FormField[]>([])
const formData = ref<Record<string, any>>({})
const approvalHistory = ref<ApprovalHistory[]>([])
const approvalComment = ref('')
const transferTarget = ref<number | null>(null)
const approveDialogVisible = ref(false)
const rejectDialogVisible = ref(false)
const approveDialogComment = ref('')
const rejectDialogComment = ref('')

const workflowNodes = ref<Array<{ id: string; type: string; name: string }>>([
  { id: '1', type: 'START', name: '提交申请' },
  { id: '2', type: 'APPROVAL', name: '部门主管审批' },
  { id: '3', type: 'APPROVAL', name: '财务审批' },
  { id: '4', type: 'END', name: '审批完成' }
])

const currentStep = ref(1)

const formatDate = (date?: string) => {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const getStatusType = (status: string): string => {
  const map: Record<string, string> = {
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
    PENDING: '待处理',
    IN_PROGRESS: '进行中',
    COMPLETED: '已完成',
    REJECTED: '已拒绝',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const getTimelineType = (action?: string): string => {
  const map: Record<string, string> = {
    APPROVE: 'success',
    REJECT: 'danger',
    TRANSFER: 'warning',
    RETURN: 'info'
  }
  return map[action || ''] || 'primary'
}

const getActionType = (action?: string): string => {
  const map: Record<string, string> = {
    APPROVE: 'success',
    REJECT: 'danger',
    TRANSFER: 'warning',
    RETURN: 'info'
  }
  return map[action || ''] || 'info'
}

const getActionText = (action?: string): string => {
  const map: Record<string, string> = {
    APPROVE: '通过',
    REJECT: '拒绝',
    TRANSFER: '转办',
    RETURN: '退回'
  }
  return map[action || ''] || action || ''
}

const getNodeDescription = (_node: any, _index: number): string => {
  return ''
}

const getStepStatus = (index: number): string => {
  if (index < currentStep.value) return 'success'
  if (index === currentStep.value) return 'process'
  return ''
}

const loadTask = (id: number) => {
  task.value = {
    id: id,
    taskNo: 'TK20240428103000000001',
    workflowInstanceId: 1,
    nodeId: 101,
    nodeName: '部门主管审批',
    nodeType: 'APPROVAL',
    assignee: { id: 2, username: 'approver', realName: '张主管', roles: ['ROLE_APPROVER', 'ROLE_USER'] } as any,
    submitter: { id: 3, username: 'user', realName: '李员工', roles: ['ROLE_USER'] } as any,
    status: 'PENDING' as any,
    priority: 1,
    createdAt: '2024-04-28T10:30:00',
    claimTime: '2024-04-28T10:35:00'
  }
  
  formFields.value = [
    { id: 'f1', fieldName: 'itemName', label: '物品名称', type: 'TEXT', required: true },
    { id: 'f2', fieldName: 'quantity', label: '数量', type: 'NUMBER', required: true },
    { id: 'f3', fieldName: 'unitPrice', label: '单价', type: 'NUMBER', required: true },
    { id: 'f4', fieldName: 'totalAmount', label: '总金额', type: 'NUMBER', required: true },
    { id: 'f5', fieldName: 'urgency', label: '紧急程度', type: 'SELECT', required: true, options: [
      { label: '紧急', value: 'urgent' },
      { label: '一般', value: 'normal' },
      { label: '低', value: 'low' }
    ]},
    { id: 'f6', fieldName: 'reason', label: '采购原因', type: 'TEXT', required: false }
  ]
  
  formData.value = {
    itemName: '办公电脑',
    quantity: 5,
    unitPrice: 5000,
    totalAmount: 25000,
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
  
  currentStep.value = 1
}

const handleBack = () => {
  router.push('/tasks')
}

const handleApprove = () => {
  approveDialogComment.value = approvalComment.value
  approveDialogVisible.value = true
}

const handleReject = () => {
  rejectDialogComment.value = approvalComment.value
  rejectDialogVisible.value = true
}

const handleTransfer = () => {
  if (!transferTarget.value) {
    ElMessage.warning('请选择要转办的用户')
    return
  }
  
  ElMessageBox.confirm('确定要将此任务转办给其他用户吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    ElMessage.success('转办成功')
    router.push('/tasks')
  }).catch(() => {})
}

const doApprove = () => {
  approveDialogVisible.value = false
  
  ElMessage.success('审批通过成功')
  router.push('/tasks')
}

const doReject = () => {
  if (!rejectDialogComment.value.trim()) {
    ElMessage.warning('请输入拒绝原因')
    return
  }
  
  rejectDialogVisible.value = false
  
  ElMessage.success('审批拒绝成功')
  router.push('/tasks')
}

watch(
  taskId,
  (id) => {
    if (id) {
      loadTask(id)
    }
  },
  { immediate: true }
)

onMounted(() => {
  if (taskId.value) {
    loadTask(taskId.value)
  }
})
</script>
