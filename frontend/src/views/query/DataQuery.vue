<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-800">数据查询</h1>
      <el-button type="primary" @click="exportData">
        <el-icon><Download /></el-icon>
        导出数据
      </el-button>
    </div>
    
    <el-card class="shadow-sm">
      <template #header>
        <span class="text-gray-700 font-medium">查询条件</span>
      </template>
      
      <el-form
        ref="queryFormRef"
        :model="queryForm"
        label-width="100px"
        class="grid grid-cols-1 md:grid-cols-3 gap-4"
      >
        <el-form-item label="表单类型">
          <el-select
            v-model="queryForm.templateId"
            placeholder="请选择表单类型"
            clearable
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="template in templates"
              :key="template.id"
              :label="template.name"
              :value="template.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="状态">
          <el-select
            v-model="queryForm.status"
            placeholder="请选择状态"
            clearable
            style="width: 100%"
          >
            <el-option label="草稿" value="DRAFT" />
            <el-option label="待提交" value="PENDING" />
            <el-option label="审批中" value="IN_PROGRESS" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已拒绝" value="REJECTED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="提交人">
          <el-input
            v-model="queryForm.submitterKeyword"
            placeholder="请输入提交人姓名/用户名"
            clearable
          />
        </el-form-item>
        
        <el-form-item label="提交日期">
          <el-date-picker
            v-model="queryForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="单据编号">
          <el-input
            v-model="queryForm.instanceNo"
            placeholder="请输入单据编号"
            clearable
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="shadow-sm">
      <template #header>
        <div class="flex items-center justify-between">
          <span class="text-gray-700 font-medium">查询结果</span>
          <span class="text-sm text-gray-500">
            共 <span class="text-primary font-medium">{{ total }}</span> 条记录
          </span>
        </div>
      </template>
      
      <el-table
        :data="queryResults"
        style="width: 100%"
        v-loading="loading"
        row-key="id"
        border
      >
        <el-table-column type="selection" width="55" align="center" />
        
        <el-table-column prop="instanceNo" label="单据编号" width="180" fixed />
        
        <el-table-column prop="title" label="标题" min-width="200" />
        
        <el-table-column prop="templateName" label="表单类型" width="150">
          <template #default="{ row }">
            <el-tag size="small">{{ row.templateName }}</el-tag>
          </template>
        </el-table-column>
        
        <el-table-column prop="submitterName" label="提交人" width="120" />
        
        <el-table-column prop="departmentName" label="部门" width="120" />
        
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
            {{ formatDate(row.submittedAt) || '-' }}
          </template>
        </el-table-column>
        
        <el-table-column prop="completedAt" label="完成时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.completedAt) || '-' }}
          </template>
        </el-table-column>
        
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleViewDetail(row)">详情</el-button>
            <el-button type="primary" link @click="handleViewWorkflow(row)" v-if="row.status === 'IN_PROGRESS'">进度</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="mt-4 flex justify-between items-center">
        <div class="text-sm text-gray-500">
          已选择 <span class="text-primary font-medium">{{ selectedRows.length }}</span> 条
        </div>
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSearch"
          @current-change="handleSearch"
        />
      </div>
    </el-card>
    
    <el-dialog
      v-model="detailVisible"
      title="表单详情"
      width="700px"
      :close-on-click-modal="false"
    >
      <div v-if="selectedForm" class="space-y-4">
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="单据编号">{{ selectedForm.instanceNo }}</el-descriptions-item>
          <el-descriptions-item label="表单类型">{{ selectedForm.templateName }}</el-descriptions-item>
          <el-descriptions-item label="提交人">{{ selectedForm.submitterName }}</el-descriptions-item>
          <el-descriptions-item label="部门">{{ selectedForm.departmentName }}</el-descriptions-item>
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
        
        <el-divider content-position="left">表单数据</el-divider>
        
        <el-table :data="formDataList" style="width: 100%" size="small">
          <el-table-column prop="label" label="字段名称" width="150" />
          <el-table-column prop="value" label="字段值" />
        </el-table>
        
        <el-divider content-position="left">审批历史</el-divider>
        
        <el-timeline>
          <el-timeline-item
            v-for="(history, index) in approvalHistory"
            :key="index"
            :timestamp="formatDate(history.actionTime)"
            placement="top"
            :type="history.action === 'APPROVE' ? 'success' : 'danger'"
          >
            <div class="p-2">
              <div class="flex items-center justify-between mb-1">
                <span class="font-medium">{{ history.approverName }}</span>
                <el-tag :type="history.action === 'APPROVE' ? 'success' : 'danger'" size="small">
                  {{ history.action === 'APPROVE' ? '通过' : '拒绝' }}
                </el-tag>
              </div>
              <p class="text-sm text-gray-600">{{ history.nodeName }}</p>
              <p v-if="history.comment" class="text-sm text-gray-500 mt-1">
                意见：{{ history.comment }}
              </p>
            </div>
          </el-timeline-item>
          
          <el-timeline-item v-if="approvalHistory.length === 0" type="info">
            <span class="text-gray-500">暂无审批历史</span>
          </el-timeline-item>
        </el-timeline>
      </div>
      
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Download } from '@element-plus/icons-vue'
import type { FormInstance, FormTemplate, ApprovalHistory } from '@/types'
import dayjs from 'dayjs'

const queryFormRef = ref<InstanceType<typeof ElForm>>()
const loading = ref(false)
const detailVisible = ref(false)

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const templates = ref<FormTemplate[]>([])
const selectedRows = ref<any[]>([])
const selectedForm = ref<any>(null)
const approvalHistory = ref<ApprovalHistory[]>([])

const queryForm = reactive({
  templateId: null as number | null,
  status: '',
  submitterKeyword: '',
  dateRange: undefined as [string, string] | undefined,
  instanceNo: ''
})

interface QueryResult {
  id: number
  instanceNo: string
  title?: string
  templateName: string
  submitterName: string
  departmentName: string
  status: string
  currentNodeName?: string
  submittedAt?: string
  completedAt?: string
  formData?: Record<string, any>
}

const queryResults = ref<QueryResult[]>([])

const formDataList = computed(() => {
  if (!selectedForm.value || !selectedForm.value.formData) return []
  
  const mockFields: Record<string, string> = {
    itemName: '物品名称',
    quantity: '数量',
    unitPrice: '单价',
    totalAmount: '总金额',
    urgency: '紧急程度',
    startDate: '开始日期',
    endDate: '结束日期',
    destination: '目的地',
    reason: '原因'
  }
  
  const urgencyMap: Record<string, string> = {
    urgent: '紧急',
    normal: '一般',
    low: '低'
  }
  
  return Object.entries(selectedForm.value.formData).map(([key, value]) => ({
    label: mockFields[key] || key,
    value: urgencyMap[value as string] || value || '-'
  }))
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

const loadTemplates = () => {
  templates.value = [
    { id: 1, name: '采购申请单', code: 'PURCHASE_001', fields: [], version: 1, isEnabled: true, isPublished: true, createdAt: '', updatedAt: '' },
    { id: 2, name: '差旅费报销单', code: 'EXPENSE_001', fields: [], version: 1, isEnabled: true, isPublished: true, createdAt: '', updatedAt: '' },
    { id: 3, name: '请假申请单', code: 'LEAVE_001', fields: [], version: 1, isEnabled: true, isPublished: true, createdAt: '', updatedAt: '' },
    { id: 4, name: '办公用品领用单', code: 'SUPPLY_001', fields: [], version: 1, isEnabled: true, isPublished: true, createdAt: '', updatedAt: '' }
  ]
}

const handleSearch = () => {
  loading.value = true
  
  queryResults.value = [
    {
      id: 1,
      instanceNo: 'FF20240428103000000001',
      title: '采购申请单-办公电脑',
      templateName: '采购申请单',
      submitterName: '李员工',
      departmentName: '技术部',
      status: 'IN_PROGRESS',
      currentNodeName: '部门主管审批',
      submittedAt: '2024-04-28T10:30:00',
      formData: {
        itemName: '办公电脑',
        quantity: 5,
        unitPrice: 5000,
        totalAmount: 25000,
        urgency: 'normal'
      }
    },
    {
      id: 2,
      instanceNo: 'FF20240427142000000002',
      title: '差旅费报销单-北京出差',
      templateName: '差旅费报销单',
      submitterName: '王员工',
      departmentName: '销售部',
      status: 'COMPLETED',
      submittedAt: '2024-04-27T14:20:00',
      completedAt: '2024-04-28T09:15:00',
      formData: {
        startDate: '2024-04-20',
        endDate: '2024-04-23',
        destination: '北京',
        totalAmount: 3500,
        reason: '客户拜访'
      }
    },
    {
      id: 3,
      instanceNo: 'FF20240426164500000003',
      title: '请假申请单-年假5天',
      templateName: '请假申请单',
      submitterName: '李员工',
      departmentName: '技术部',
      status: 'REJECTED',
      submittedAt: '2024-04-26T16:45:00',
      completedAt: '2024-04-26T17:30:00',
      formData: {
        startDate: '2024-05-01',
        endDate: '2024-05-05',
        reason: '年假休息'
      }
    },
    {
      id: 4,
      instanceNo: 'FF20240425091500000004',
      title: '采购申请单-办公用品',
      templateName: '采购申请单',
      submitterName: '赵员工',
      departmentName: '行政部',
      status: 'IN_PROGRESS',
      currentNodeName: '财务审批',
      submittedAt: '2024-04-25T09:15:00',
      formData: {
        itemName: '打印纸',
        quantity: 10,
        totalAmount: 200,
        urgency: 'low'
      }
    },
    {
      id: 5,
      instanceNo: 'FF20240424110000000005',
      title: '办公用品领用单',
      templateName: '办公用品领用单',
      submitterName: '钱员工',
      departmentName: '财务部',
      status: 'COMPLETED',
      submittedAt: '2024-04-24T11:00:00',
      completedAt: '2024-04-24T11:30:00',
      formData: {
        itemName: '笔记本、笔',
        quantity: 5
      }
    }
  ]
  
  total.value = queryResults.value.length
  loading.value = false
}

const handleReset = () => {
  queryForm.templateId = null
  queryForm.status = ''
  queryForm.submitterKeyword = ''
  queryForm.dateRange = undefined
  queryForm.instanceNo = ''
  currentPage.value = 1
  
  handleSearch()
}

const handleViewDetail = (row: QueryResult) => {
  selectedForm.value = row
  
  approvalHistory.value = [
    {
      id: 1,
      workflowInstanceId: 1,
      nodeId: 100,
      nodeName: '提交申请',
      approverName: row.submitterName,
      action: 'APPROVE' as any,
      comment: '申请提交',
      actionTime: row.submittedAt || '',
      sequence: 1
    }
  ]
  
  if (row.status === 'COMPLETED' || row.status === 'REJECTED') {
    approvalHistory.value.push({
      id: 2,
      workflowInstanceId: 1,
      nodeId: 101,
      nodeName: '部门主管审批',
      approverName: '张主管',
      action: row.status === 'COMPLETED' ? 'APPROVE' as any : 'REJECT' as any,
      comment: row.status === 'COMPLETED' ? '同意' : '审批不通过',
      actionTime: row.completedAt || '',
      sequence: 2
    })
  }
  
  detailVisible.value = true
}

const handleViewWorkflow = (row: QueryResult) => {
  ElMessage.info('正在打开流程进度查看...')
}

const exportData = () => {
  if (selectedRows.value.length === 0) {
    ElMessageBox.confirm(
      '当前未选择任何记录，将导出全部查询结果。是否继续？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(() => {
      ElMessage.success('导出任务已开始，导出完成后将自动下载')
    }).catch(() => {})
  } else {
    ElMessage.success(`已选择 ${selectedRows.value.length} 条记录，正在导出...`)
  }
}

onMounted(() => {
  loadTemplates()
  handleSearch()
})
</script>
