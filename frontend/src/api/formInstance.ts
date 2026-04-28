import { get, post, put, del } from '@/utils/request'
import type { ApiResponse, FormInstance, WorkflowStatus } from '@/types'

export interface FormInstanceQueryParams {
  templateId?: number
  status?: WorkflowStatus
  submitterId?: number
  departmentId?: number
  keyword?: string
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}

export interface FormInstanceCreateData {
  templateId: number
  formData: Record<string, any>
  title?: string
}

export interface FormInstanceUpdateData {
  formData?: Record<string, any>
  title?: string
}

export interface FormInstancePageResponse {
  content: FormInstance[]
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
}

export const formInstanceApi = {
  getMyForms: (params?: FormInstanceQueryParams): Promise<ApiResponse<FormInstance[]>> => {
    return get<ApiResponse<FormInstance[]>>('/form-instances/my', params)
  },

  getMyFormsPage: (params?: FormInstanceQueryParams): Promise<ApiResponse<FormInstancePageResponse>> => {
    return get<ApiResponse<FormInstancePageResponse>>('/form-instances/my/page', params)
  },

  getMyPending: (params?: FormInstanceQueryParams): Promise<ApiResponse<FormInstance[]>> => {
    return get<ApiResponse<FormInstance[]>>('/form-instances/my/pending', params)
  },

  getMyDrafts: (params?: FormInstanceQueryParams): Promise<ApiResponse<FormInstance[]>> => {
    return get<ApiResponse<FormInstance[]>>('/form-instances/my/drafts', params)
  },

  getAll: (params?: FormInstanceQueryParams): Promise<ApiResponse<FormInstance[]>> => {
    return get<ApiResponse<FormInstance[]>>('/form-instances', params)
  },

  getPage: (params?: FormInstanceQueryParams): Promise<ApiResponse<FormInstancePageResponse>> => {
    return get<ApiResponse<FormInstancePageResponse>>('/form-instances/page', params)
  },

  getById: (id: number): Promise<ApiResponse<FormInstance>> => {
    return get<ApiResponse<FormInstance>>(`/form-instances/${id}`)
  },

  getByInstanceNo: (instanceNo: string): Promise<ApiResponse<FormInstance>> => {
    return get<ApiResponse<FormInstance>>(`/form-instances/no/${instanceNo}`)
  },

  getByTemplate: (templateId: number): Promise<ApiResponse<FormInstance[]>> => {
    return get<ApiResponse<FormInstance[]>>(`/form-instances/template/${templateId}`)
  },

  createDraft: (data: FormInstanceCreateData): Promise<ApiResponse<FormInstance>> => {
    return post<ApiResponse<FormInstance>>('/form-instances/draft', data)
  },

  submit: (data: FormInstanceCreateData): Promise<ApiResponse<FormInstance>> => {
    return post<ApiResponse<FormInstance>>('/form-instances/submit', data)
  },

  submitDraft: (id: number, formData?: Record<string, any>): Promise<ApiResponse<FormInstance>> => {
    return post<ApiResponse<FormInstance>>(`/form-instances/${id}/submit`, { formData })
  },

  updateDraft: (id: number, data: FormInstanceUpdateData): Promise<ApiResponse<FormInstance>> => {
    return put<ApiResponse<FormInstance>>(`/form-instances/${id}/draft`, data)
  },

  cancel: (id: number): Promise<ApiResponse<void>> => {
    return post<ApiResponse<void>>(`/form-instances/${id}/cancel`)
  },

  delete: (id: number): Promise<ApiResponse<void>> => {
    return del<ApiResponse<void>>(`/form-instances/${id}`)
  }
}

export default formInstanceApi
