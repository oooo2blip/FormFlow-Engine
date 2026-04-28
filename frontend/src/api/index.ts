export { authApi } from './auth'
export { userApi } from './user'
export { departmentApi } from './department'
export { formTemplateApi } from './formTemplate'
export { workflowDefinitionApi } from './workflowDefinition'
export { formInstanceApi } from './formInstance'
export { taskApi } from './task'

import type { ApiResponse } from '@/types'

export function isApiSuccess<T>(response: ApiResponse<T>): response is ApiResponse<T> & { success: true } {
  return response.success === true
}

export function extractData<T>(response: ApiResponse<T>): T | null {
  return response.success ? response.data : null
}

export interface PaginationParams {
  page?: number
  size?: number
}

export interface PageResult<T> {
  content: T[]
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
}
