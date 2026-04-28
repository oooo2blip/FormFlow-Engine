import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User, LoginRequest, LoginResponse, RegisterRequest, ApiResponse } from '@/types'
import { getToken, setToken, removeToken, getUser, setUser, removeUser } from '@/utils/auth'
import { authApi } from '@/api/auth'
import router from '@/router'

export interface UserInfo {
  id: number
  username: string
  realName?: string
  email?: string
  phone?: string
  departmentId?: number
  departmentName?: string
  roles: string[]
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(getToken())
  const userInfo = ref<UserInfo | null>(getUser() as UserInfo | null)
  const loading = ref(false)

  const isLoggedIn = computed(() => !!token.value && !!userInfo.value)
  const isAdmin = computed(() => userInfo.value?.roles?.includes('ROLE_ADMIN') || false)
  const isApprover = computed(() => userInfo.value?.roles?.includes('ROLE_APPROVER') || false)
  const roles = computed(() => userInfo.value?.roles || [])
  const userId = computed(() => userInfo.value?.id)
  const userName = computed(() => userInfo.value?.realName || userInfo.value?.username)
  const userRealName = computed(() => userInfo.value?.realName)

  async function login(loginForm: LoginRequest): Promise<ApiResponse<LoginResponse>> {
    loading.value = true
    try {
      const result = await authApi.login(loginForm)
      
      if (result.success && result.data) {
        token.value = result.data.token
        userInfo.value = {
          id: result.data.id,
          username: result.data.username,
          realName: result.data.realName,
          email: result.data.email,
          phone: result.data.phone,
          departmentId: result.data.departmentId,
          departmentName: result.data.departmentName,
          roles: result.data.roles
        }
        
        setToken(result.data.token)
        setUser(userInfo.value)
      }
      
      return result
    } finally {
      loading.value = false
    }
  }

  async function register(registerForm: RegisterRequest): Promise<ApiResponse<void>> {
    loading.value = true
    try {
      return await authApi.register(registerForm)
    } finally {
      loading.value = false
    }
  }

  async function logout(): Promise<void> {
    token.value = null
    userInfo.value = null
    removeToken()
    removeUser()
    
    await router.push('/login')
  }

  function updateUserInfo(info: Partial<UserInfo>): void {
    if (userInfo.value) {
      userInfo.value = { ...userInfo.value, ...info }
      setUser(userInfo.value)
    }
  }

  function hasRole(role: string | string[]): boolean {
    if (!userInfo.value?.roles) return false
    
    const userRoles = userInfo.value.roles
    const checkRoles = Array.isArray(role) ? role : [role]
    
    return checkRoles.some(r => userRoles.includes(r))
  }

  function hasAnyRole(roles: string[]): boolean {
    if (!userInfo.value?.roles) return false
    return roles.some(role => userInfo.value!.roles.includes(role))
  }

  function hasAllRoles(roles: string[]): boolean {
    if (!userInfo.value?.roles) return false
    return roles.every(role => userInfo.value!.roles.includes(role))
  }

  return {
    token,
    userInfo,
    loading,
    isLoggedIn,
    isAdmin,
    isApprover,
    roles,
    userId,
    userName,
    userRealName,
    login,
    register,
    logout,
    updateUserInfo,
    hasRole,
    hasAnyRole,
    hasAllRoles
  }
})
