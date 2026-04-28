import { get, post, put, del } from '@/utils/request'
import type { ApiResponse, User, Department } from '@/types'

export interface UserQueryParams {
  keyword?: string
  role?: string
  departmentId?: number
  page?: number
  size?: number
}

export interface UserCreateData {
  username: string
  password: string
  realName: string
  email?: string
  phone?: string
  departmentId?: number
  roles: string[]
}

export interface UserUpdateData {
  realName?: string
  email?: string
  phone?: string
  departmentId?: number
  roles?: string[]
}

export interface UserPageResponse {
  content: User[]
  totalElements: number
  totalPages: number
  currentPage: number
  pageSize: number
}

export const userApi = {
  getList: (params?: UserQueryParams): Promise<ApiResponse<User[]>> => {
    return get<ApiResponse<User[]>>('/users', params)
  },

  getPage: (params?: UserQueryParams): Promise<ApiResponse<UserPageResponse>> => {
    return get<ApiResponse<UserPageResponse>>('/users/page', params)
  },

  getById: (id: number): Promise<ApiResponse<User>> => {
    return get<ApiResponse<User>>(`/users/${id}`)
  },

  create: (data: UserCreateData): Promise<ApiResponse<User>> => {
    return post<ApiResponse<User>>('/users', data)
  },

  update: (id: number, data: UserUpdateData): Promise<ApiResponse<User>> => {
    return put<ApiResponse<User>>(`/users/${id}`, data)
  },

  delete: (id: number): Promise<ApiResponse<void>> => {
    return del<ApiResponse<void>>(`/users/${id}`)
  },

  resetPassword: (id: number): Promise<ApiResponse<void>> => {
    return post<ApiResponse<void>>(`/users/${id}/reset-password`)
  },

  enable: (id: number): Promise<ApiResponse<User>> => {
    return post<ApiResponse<User>>(`/users/${id}/enable`)
  },

  disable: (id: number): Promise<ApiResponse<User>> => {
    return post<ApiResponse<User>>(`/users/${id}/disable`)
  },

  getApprovers: (): Promise<ApiResponse<User[]>> => {
    return get<ApiResponse<User[]>>('/users/approvers')
  },

  getByDepartment: (departmentId: number): Promise<ApiResponse<User[]>> => {
    return get<ApiResponse<User[]>>(`/users/department/${departmentId}`)
  }
}

export default userApi
