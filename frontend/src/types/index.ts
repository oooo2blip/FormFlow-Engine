export interface User {
  id: number
  username: string
  realName?: string
  email?: string
  phone?: string
  departmentId?: number
  departmentName?: string
  roles: string[]
}

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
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

export interface RegisterRequest {
  username: string
  password: string
  realName?: string
  email?: string
  phone?: string
  departmentId?: number
}

export interface ApiResponse<T = any> {
  success: boolean
  message: string
  data: T
  code: number
}

export interface Department {
  id: number
  name: string
  code: string
  description?: string
  parentId?: number
  children?: Department[]
  sortOrder: number
  isActive: boolean
}

export type FieldType = 'TEXT' | 'NUMBER' | 'SELECT' | 'DATE' | 'RADIO' | 'CHECKBOX' | 'FILE'

export interface FormField {
  id: string
  fieldName: string
  label: string
  type: FieldType
  required: boolean
  defaultValue?: any
  placeholder?: string
  min?: number
  max?: number
  minLength?: number
  maxLength?: number
  options?: { label: string; value: any }[]
  multiple?: boolean
  accept?: string
  maxSize?: number
}

export interface FormTemplate {
  id: number
  name: string
  code: string
  description?: string
  category?: string
  schema?: Record<string, any>
  fields: FormField[]
  workflowDefinitionId?: number
  version: number
  isEnabled: boolean
  isPublished: boolean
  createdAt: string
  updatedAt: string
}

export type WorkflowStatus = 'DRAFT' | 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'REJECTED' | 'CANCELLED'

export type ApprovalAction = 'APPROVE' | 'REJECT' | 'TRANSFER' | 'RETURN'

export interface WorkflowNode {
  id: string
  type: 'START' | 'APPROVAL' | 'CONDITION' | 'END'
  name: string
  assigneeType?: 'USER' | 'ROLE' | 'DEPARTMENT_HEAD'
  assigneeId?: number
  assigneeRole?: string
  conditions?: {
    fieldId: string
    operator: '==' | '!=' | '>' | '<' | '>=' | '<='
    value: any
  }[]
}

export interface WorkflowEdge {
  id: string
  source: string
  target: string
  condition?: {
    fieldId: string
    operator: string
    value: any
  }
}

export interface WorkflowDefinition {
  id: number
  name: string
  code: string
  description?: string
  nodes: WorkflowNode[]
  edges: WorkflowEdge[]
  startNodeId?: number
  endNodeId?: number
  version: number
  isEnabled: boolean
}

export interface FormInstance {
  id: number
  instanceNo: string
  template: FormTemplate
  submitter: User
  formData: Record<string, any>
  status: WorkflowStatus
  submittedAt?: string
  completedAt?: string
  currentNodeId?: number
  title?: string
  createdAt: string
}

export interface WorkflowTask {
  id: number
  taskNo: string
  workflowInstanceId: number
  nodeId: number
  nodeName: string
  nodeType: string
  assignee?: User
  submitter: User
  status: WorkflowStatus
  action?: ApprovalAction
  comment?: string
  claimTime?: string
  completeTime?: string
  dueTime?: string
  priority: number
  createdAt: string
}

export interface ApprovalHistory {
  id: number
  workflowInstanceId: number
  nodeId: number
  nodeName: string
  approver?: User
  action: ApprovalAction
  comment?: string
  actionTime: string
  sequence: number
}
