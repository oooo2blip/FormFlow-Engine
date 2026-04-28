<template>
  <div class="space-y-6">
    <div class="flex items-center justify-between">
      <h1 class="text-2xl font-bold text-gray-800">仪表盘</h1>
      <el-button type="primary" @click="refresh">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>
    
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <el-card class="shadow-sm">
        <template #header>
          <div class="flex items-center justify-between">
            <span class="text-gray-600">待处理任务</span>
            <el-icon class="text-primary text-xl"><Clock /></el-icon>
          </div>
        </template>
        <div class="text-3xl font-bold text-gray-800">{{ stats.pendingTasks }}</div>
        <div class="text-sm text-gray-500 mt-2">
          <span class="text-green-500">↑ 12%</span> 较上周
        </div>
      </el-card>
      
      <el-card class="shadow-sm">
        <template #header>
          <div class="flex items-center justify-between">
            <span class="text-gray-600">我提交的表单</span>
            <el-icon class="text-success text-xl"><Document /></el-icon>
          </div>
        </template>
        <div class="text-3xl font-bold text-gray-800">{{ stats.myForms }}</div>
        <div class="text-sm text-gray-500 mt-2">
          <span class="text-green-500">↑ 8%</span> 较上月
        </div>
      </el-card>
      
      <el-card class="shadow-sm">
        <template #header>
          <div class="flex items-center justify-between">
            <span class="text-gray-600">已审批</span>
            <el-icon class="text-warning text-xl"><Check /></el-icon>
          </div>
        </template>
        <div class="text-3xl font-bold text-gray-800">{{ stats.approved }}</div>
        <div class="text-sm text-gray-500 mt-2">
          <span class="text-green-500">↑ 15%</span> 较上月
        </div>
      </el-card>
      
      <el-card class="shadow-sm">
        <template #header>
          <div class="flex items-center justify-between">
            <span class="text-gray-600">已拒绝</span>
            <el-icon class="text-danger text-xl"><Close /></el-icon>
          </div>
        </template>
        <div class="text-3xl font-bold text-gray-800">{{ stats.rejected }}</div>
        <div class="text-sm text-gray-500 mt-2">
          <span class="text-red-500">↓ 3%</span> 较上月
        </div>
      </el-card>
    </div>
    
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <el-card class="shadow-sm">
        <template #header>
          <div class="flex items-center justify-between">
            <span class="text-gray-700 font-medium">最近提交</span>
            <router-link to="/my-forms" class="text-primary text-sm">查看全部</router-link>
          </div>
        </template>
        <el-table :data="recentForms" style="width: 100%">
          <el-table-column prop="title" label="标题" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
        </el-table>
      </el-card>
      
      <el-card class="shadow-sm">
        <template #header>
          <div class="flex items-center justify-between">
            <span class="text-gray-700 font-medium">待我审批</span>
            <router-link to="/tasks" class="text-primary text-sm">查看全部</router-link>
          </div>
        </template>
        <el-table :data="pendingTasks" style="width: 100%">
          <el-table-column prop="title" label="任务标题" />
          <el-table-column prop="submitter" label="提交人" width="100" />
          <el-table-column prop="createdAt" label="提交时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="handleViewTask(row)">处理</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
    
    <el-card class="shadow-sm">
      <template #header>
        <span class="text-gray-700 font-medium">快速操作</span>
      </template>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
        <router-link to="/form-submit" class="flex flex-col items-center justify-center p-6 bg-blue-50 rounded-lg hover:bg-blue-100 transition cursor-pointer">
          <el-icon class="text-primary text-3xl mb-2"><EditPen /></el-icon>
          <span class="text-gray-700">提交表单</span>
        </router-link>
        
        <router-link to="/my-forms" class="flex flex-col items-center justify-center p-6 bg-green-50 rounded-lg hover:bg-green-100 transition cursor-pointer">
          <el-icon class="text-success text-3xl mb-2"><Document /></el-icon>
          <span class="text-gray-700">我的表单</span>
        </router-link>
        
        <router-link to="/tasks" class="flex flex-col items-center justify-center p-6 bg-yellow-50 rounded-lg hover:bg-yellow-100 transition cursor-pointer">
          <el-icon class="text-warning text-3xl mb-2"><TodoList /></el-icon>
          <span class="text-gray-700">任务中心</span>
        </router-link>
        
        <router-link to="/query" class="flex flex-col items-center justify-center p-6 bg-purple-50 rounded-lg hover:bg-purple-100 transition cursor-pointer">
          <el-icon class="text-info text-3xl mb-2"><Search /></el-icon>
          <span class="text-gray-700">数据查询</span>
        </router-link>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import dayjs from 'dayjs'

const router = useRouter()

const stats = reactive({
  pendingTasks: 0,
  myForms: 0,
  approved: 0,
  rejected: 0
})

const recentForms = ref<any[]>([])
const pendingTasks = ref<any[]>([])

const formatDate = (date: string) => {
  return dayjs(date).format('YYYY-MM-DD HH:mm')
}

const getStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    'DRAFT': 'info',
    'PENDING': 'warning',
    'IN_PROGRESS': 'primary',
    'COMPLETED': 'success',
    'REJECTED': 'danger',
    'CANCELLED': 'info'
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    'DRAFT': '草稿',
    'PENDING': '待提交',
    'IN_PROGRESS': '审批中',
    'COMPLETED': '已完成',
    'REJECTED': '已拒绝',
    'CANCELLED': '已取消'
  }
  return statusMap[status] || status
}

const refresh = () => {
  loadData()
}

const handleViewTask = (row: any) => {
  router.push(`/tasks/${row.id}`)
}

const loadData = () => {
  stats.pendingTasks = 3
  stats.myForms = 12
  stats.approved = 8
  stats.rejected = 2
  
  recentForms.value = [
    { id: 1, title: '采购申请单-20240401', status: 'IN_PROGRESS', createdAt: '2024-04-28T10:30:00' },
    { id: 2, title: '差旅费报销单', status: 'COMPLETED', createdAt: '2024-04-27T14:20:00' },
    { id: 3, title: '请假申请单', status: 'REJECTED', createdAt: '2024-04-26T09:15:00' }
  ]
  
  pendingTasks.value = [
    { id: 1, title: '采购申请单-20240401', submitter: '张三', createdAt: '2024-04-28T10:30:00' },
    { id: 2, title: '设备维修申请', submitter: '李四', createdAt: '2024-04-27T16:45:00' }
  ]
}

onMounted(() => {
  loadData()
})
</script>
