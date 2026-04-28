import { get, post } from '@/utils/request'
import type { ApiResponse, WorkflowTask, ApprovalHistory, ApprovalAction } from '@/types'

export interface TaskQueryParams {
  status?: string
  keyword?: string
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}

export interface ApprovalData {
  comment?: string
}

export interface TransferData {
  targetUserId: number
  comment?: string
}

export interface TaskPageResponse {
  content: WorkflowTask[]
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
}

export const taskApi = {
  getPending: (params?: TaskQueryParams): Promise<ApiResponse<WorkflowTask[]>> => {
    return get<ApiResponse<WorkflowTask[]>>('/tasks/pending', params)
  },

  getPendingPage: (params?: TaskQueryParams): Promise<ApiResponse<TaskPageResponse>> => {
    return get<ApiResponse<TaskPageResponse>>('/tasks/pending/page', params)
  },

  getCompleted: (params?: TaskQueryParams): Promise<ApiResponse<WorkflowTask[]>> => {
    return get<ApiResponse<WorkflowTask[]>>('/tasks/completed', params)
  },

  getCompletedPage: (params?: TaskQueryParams): Promise<ApiResponse<TaskPageResponse>> => {
    return get<ApiResponse<TaskPageResponse>>('/tasks/completed/page', params)
  },

  getById: (id: number): Promise<ApiResponse<WorkflowTask>> => {
    return get<ApiResponse<WorkflowTask>>(`/tasks/${id}`)
  },

  countPending: (): Promise<ApiResponse<number>> => {
    return get<ApiResponse<number>>('/tasks/count/pending')
  },

  claim: (id: number): Promise<ApiResponse<WorkflowTask>> => {
    return post<ApiResponse<WorkflowTask>>(`/tasks/${id}/claim`)
  },

  approve: (id: number, data?: ApprovalData): Promise<ApiResponse<WorkflowTask>> => {
    return post<ApiResponse<WorkflowTask>>(`/tasks/${id}/approve`, data)
  },

  reject: (id: number, data?: ApprovalData): Promise<ApiResponse<WorkflowTask>> => {
    return post<ApiResponse<WorkflowTask>>(`/tasks/${id}/reject`, data)
  },

  transfer: (id: number, data: TransferData): Promise<ApiResponse<WorkflowTask>> => {
    return post<ApiResponse<WorkflowTask>>(`/tasks/${id}/transfer`, data)
  },

  getApprovalHistory: (workflowInstanceId: number): Promise<ApiResponse<ApprovalHistory[]>> => {
    return get<ApiResponse<ApprovalHistory[]>>(`/tasks/history/${workflowInstanceId}`)
  },

  getApprovalHistoryByTask: (taskId: number): Promise<ApiResponse<ApprovalHistory[]>> => {
    return get<ApiResponse<ApprovalHistory[]>>(`/tasks/${taskId}/history`)
  }
}

export default taskApi
