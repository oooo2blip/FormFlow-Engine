import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { User, LoginRequest, LoginResponse, RegisterRequest, ApiResponse } from '@/types'
import { getToken, setToken, removeToken, getUser, setUser, removeUser } from '@/utils/auth'
import { post } from '@/utils/request'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref<string | null>(getToken())
  const userInfo = ref<User | null>(getUser())

  const isLoggedIn = computed(() => !!token.value && !!userInfo.value)
  const isAdmin = computed(() => userInfo.value?.roles?.includes('ROLE_ADMIN') || false)
  const isApprover = computed(() => userInfo.value?.roles?.includes('ROLE_APPROVER') || false)
  const roles = computed(() => userInfo.value?.roles || [])

  async function login(loginForm: LoginRequest): Promise<ApiResponse<LoginResponse>> {
    const result = await post<ApiResponse<LoginResponse>>('/auth/login', loginForm)
    
    if (result.success && result.data) {
      token.value = result.data.token
      userInfo.value = result.data
      
      setToken(result.data.token)
      setUser(result.data)
    }
    
    return result
  }

  async function register(registerForm: RegisterRequest): Promise<ApiResponse<any>> {
    return await post<ApiResponse<any>>('/auth/register', registerForm)
  }

  async function logout(): Promise<void> {
    token.value = null
    userInfo.value = null
    removeToken()
    removeUser()
    
    await router.push('/login')
  }

  function hasRole(role: string | string[]): boolean {
    if (!userInfo.value?.roles) return false
    
    const userRoles = userInfo.value.roles
    const checkRoles = Array.isArray(role) ? role : [role]
    
    return checkRoles.some(r => userRoles.includes(r))
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    isApprover,
    roles,
    login,
    register,
    logout,
    hasRole
  }
})
