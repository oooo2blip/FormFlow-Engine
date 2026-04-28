import { get, post, put, del } from '@/utils/request'
import type { ApiResponse, WorkflowDefinition, WorkflowNode, WorkflowEdge } from '@/types'

export interface WorkflowDefinitionQueryParams {
  keyword?: string
  isEnabled?: boolean
  page?: number
  size?: number
}

export interface WorkflowDefinitionCreateData {
  name: string
  code?: string
  description?: string
  nodes?: WorkflowNode[]
  edges?: WorkflowEdge[]
  startNodeId?: number
  endNodeId?: number
}

export interface WorkflowDefinitionUpdateData {
  name?: string
  description?: string
  nodes?: WorkflowNode[]
  edges?: WorkflowEdge[]
  startNodeId?: number
  endNodeId?: number
}

export interface WorkflowDefinitionPageResponse {
  content: WorkflowDefinition[]
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
}

export const workflowDefinitionApi = {
  getAll: (): Promise<ApiResponse<WorkflowDefinition[]>> => {
    return get<ApiResponse<WorkflowDefinition[]>>('/workflow-definitions')
  },

  getEnabled: (): Promise<ApiResponse<WorkflowDefinition[]>> => {
    return get<ApiResponse<WorkflowDefinition[]>>('/workflow-definitions/enabled')
  },

  getPage: (params?: WorkflowDefinitionQueryParams): Promise<ApiResponse<WorkflowDefinitionPageResponse>> => {
    return get<ApiResponse<WorkflowDefinitionPageResponse>>('/workflow-definitions/page', params)
  },

  getById: (id: number): Promise<ApiResponse<WorkflowDefinition>> => {
    return get<ApiResponse<WorkflowDefinition>>(`/workflow-definitions/${id}`)
  },

  getByCode: (code: string): Promise<ApiResponse<WorkflowDefinition>> => {
    return get<ApiResponse<WorkflowDefinition>>(`/workflow-definitions/code/${code}`)
  },

  create: (data: WorkflowDefinitionCreateData): Promise<ApiResponse<WorkflowDefinition>> => {
    return post<ApiResponse<WorkflowDefinition>>('/workflow-definitions', data)
  },

  update: (id: number, data: WorkflowDefinitionUpdateData): Promise<ApiResponse<WorkflowDefinition>> => {
    return put<ApiResponse<WorkflowDefinition>>(`/workflow-definitions/${id}`, data)
  },

  delete: (id: number): Promise<ApiResponse<void>> => {
    return del<ApiResponse<void>>(`/workflow-definitions/${id}`)
  },

  enable: (id: number): Promise<ApiResponse<WorkflowDefinition>> => {
    return post<ApiResponse<WorkflowDefinition>>(`/workflow-definitions/${id}/enable`)
  },

  disable: (id: number): Promise<ApiResponse<WorkflowDefinition>> => {
    return post<ApiResponse<WorkflowDefinition>>(`/workflow-definitions/${id}/disable`)
  }
}

export default workflowDefinitionApi
