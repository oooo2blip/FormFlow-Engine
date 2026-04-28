import { post } from '@/utils/request'
import type { LoginRequest, LoginResponse, RegisterRequest, ApiResponse } from '@/types'

export interface LoginData {
  username: string
  password: string
}

export interface RegisterData {
  username: string
  password: string
  realName?: string
  email?: string
  phone?: string
  departmentId?: number
}

export interface JwtPayload {
  token: string
  type: string
  id: number
  username: string
  realName?: string
  email?: string
  phone?: string
  departmentId?: number
  departmentName?: string
  roles: string[]
}

export const authApi = {
  login: (data: LoginData): Promise<ApiResponse<JwtPayload>> => {
    return post<ApiResponse<JwtPayload>>('/auth/login', data)
  },

  register: (data: RegisterData): Promise<ApiResponse<void>> => {
    return post<ApiResponse<void>>('/auth/register', data)
  },

  initRoles: (): Promise<ApiResponse<void>> => {
    return post<ApiResponse<void>>('/auth/init-roles')
  }
}

export default authApi
