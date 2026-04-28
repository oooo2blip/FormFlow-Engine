import { get, post, put, del } from '@/utils/request'
import type { ApiResponse, FormTemplate, FormField } from '@/types'

export interface FormTemplateQueryParams {
  keyword?: string
  category?: string
  isEnabled?: boolean
  isPublished?: boolean
  page?: number
  size?: number
}

export interface FormTemplateCreateData {
  name: string
  code?: string
  description?: string
  category?: string
  schema?: Record<string, any>
  fields?: FormField[]
  workflowDefinitionId?: number
}

export interface FormTemplateUpdateData {
  name?: string
  description?: string
  category?: string
  schema?: Record<string, any>
  fields?: FormField[]
  workflowDefinitionId?: number
}

export interface FormTemplatePageResponse {
  content: FormTemplate[]
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
}

export const formTemplateApi = {
  getAll: (): Promise<ApiResponse<FormTemplate[]>> => {
    return get<ApiResponse<FormTemplate[]>>('/form-templates')
  },

  getAllForAdmin: (): Promise<ApiResponse<FormTemplate[]>> => {
    return get<ApiResponse<FormTemplate[]>>('/form-templates/all')
  },

  getPublished: (): Promise<ApiResponse<FormTemplate[]>> => {
    return get<ApiResponse<FormTemplate[]>>('/form-templates/published')
  },

  getPage: (params?: FormTemplateQueryParams): Promise<ApiResponse<FormTemplatePageResponse>> => {
    return get<ApiResponse<FormTemplatePageResponse>>('/form-templates/page', params)
  },

  getById: (id: number): Promise<ApiResponse<FormTemplate>> => {
    return get<ApiResponse<FormTemplate>>(`/form-templates/${id}`)
  },

  getByCode: (code: string): Promise<ApiResponse<FormTemplate>> => {
    return get<ApiResponse<FormTemplate>>(`/form-templates/code/${code}`)
  },

  create: (data: FormTemplateCreateData): Promise<ApiResponse<FormTemplate>> => {
    return post<ApiResponse<FormTemplate>>('/form-templates', data)
  },

  update: (id: number, data: FormTemplateUpdateData): Promise<ApiResponse<FormTemplate>> => {
    return put<ApiResponse<FormTemplate>>(`/form-templates/${id}`, data)
  },

  delete: (id: number): Promise<ApiResponse<void>> => {
    return del<ApiResponse<void>>(`/form-templates/${id}`)
  },

  publish: (id: number): Promise<ApiResponse<FormTemplate>> => {
    return post<ApiResponse<FormTemplate>>(`/form-templates/${id}/publish`)
  },

  unpublish: (id: number): Promise<ApiResponse<FormTemplate>> => {
    return post<ApiResponse<FormTemplate>>(`/form-templates/${id}/unpublish`)
  },

  enable: (id: number): Promise<ApiResponse<FormTemplate>> => {
    return post<ApiResponse<FormTemplate>>(`/form-templates/${id}/enable`)
  },

  disable: (id: number): Promise<ApiResponse<FormTemplate>> => {
    return post<ApiResponse<FormTemplate>>(`/form-templates/${id}/disable`)
  }
}

export default formTemplateApi
