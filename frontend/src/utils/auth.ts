const TokenKey = 'formflow_token'
const UserKey = 'formflow_user'

export function getToken(): string | null {
  return localStorage.getItem(TokenKey)
}

export function setToken(token: string): void {
  localStorage.setItem(TokenKey, token)
}

export function removeToken(): void {
  localStorage.removeItem(TokenKey)
}

export function getUser(): any | null {
  const user = localStorage.getItem(UserKey)
  return user ? JSON.parse(user) : null
}

export function setUser(user: any): void {
  localStorage.setItem(UserKey, JSON.stringify(user))
}

export function removeUser(): void {
  localStorage.removeItem(UserKey)
}

export function clearAuth(): void {
  removeToken()
  removeUser()
}

export function hasRole(roles: string[] | string): boolean {
  const user = getUser()
  if (!user || !user.roles) return false
  
  const userRoles = user.roles
  const checkRoles = Array.isArray(roles) ? roles : [roles]
  
  return checkRoles.some(role => userRoles.includes(role))
}
