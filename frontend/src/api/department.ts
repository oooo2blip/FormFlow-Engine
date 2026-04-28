import { get, post, put, del } from '@/utils/request'
import type { ApiResponse, Department } from '@/types'

export interface DepartmentCreateData {
  name: string
  code: string
  description?: string
  parentId?: number
  sortOrder?: number
}

export interface DepartmentUpdateData {
  name?: string
  description?: string
  parentId?: number
  sortOrder?: number
}

export const departmentApi = {
  getTree: (): Promise<ApiResponse<Department[]>> => {
    return get<ApiResponse<Department[]>>('/departments/tree')
  },

  getAll: (): Promise<ApiResponse<Department[]>> => {
    return get<ApiResponse<Department[]>>('/departments')
  },

  getById: (id: number): Promise<ApiResponse<Department>> => {
    return get<ApiResponse<Department>>(`/departments/${id}`)
  },

  getByCode: (code: string): Promise<ApiResponse<Department>> => {
    return get<ApiResponse<Department>>(`/departments/code/${code}`)
  },

  getRoots: (): Promise<ApiResponse<Department[]>> => {
    return get<ApiResponse<Department[]>>('/departments/roots')
  },

  getChildren: (parentId: number): Promise<ApiResponse<Department[]>> => {
    return get<ApiResponse<Department[]>>(`/departments/${parentId}/children`)
  },

  create: (data: DepartmentCreateData): Promise<ApiResponse<Department>> => {
    return post<ApiResponse<Department>>('/departments', data)
  },

  update: (id: number, data: DepartmentUpdateData): Promise<ApiResponse<Department>> => {
    return put<ApiResponse<Department>>(`/departments/${id}`, data)
  },

  delete: (id: number): Promise<ApiResponse<void>> => {
    return del<ApiResponse<void>>(`/departments/${id}`)
  },

  enable: (id: number): Promise<ApiResponse<Department>> => {
    return post<ApiResponse<Department>>(`/departments/${id}/enable`)
  },

  disable: (id: number): Promise<ApiResponse<Department>> => {
    return post<ApiResponse<Department>>(`/departments/${id}/disable`)
  }
}

export default departmentApi
