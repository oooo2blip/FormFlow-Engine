<template>
  <div class="flex h-full border border-gray-200 rounded-lg overflow-hidden bg-white">
    <div class="w-64 bg-gray-50 border-r border-gray-200 p-4 overflow-y-auto">
      <h3 class="text-sm font-medium text-gray-700 mb-4">节点组件</h3>
      <div class="space-y-2">
        <div
          v-for="item in nodeComponents"
          :key="item.type"
          class="flex items-center p-3 bg-white border border-gray-200 rounded-lg cursor-move hover:border-primary hover:bg-blue-50 transition"
          draggable="true"
          @dragstart="handleDragStart($event, item.type)"
        >
          <el-icon class="mr-2 text-primary"><component :is="item.icon" /></el-icon>
          <span class="text-sm text-gray-700">{{ item.label }}</span>
        </div>
      </div>
      
      <el-divider content-position="left">操作说明</el-divider>
      <div class="text-xs text-gray-500 space-y-1">
        <p>• 拖拽节点组件到画布</p>
        <p>• 点击节点查看属性</p>
        <p>• 拖拽节点可以移动位置</p>
        <p>• 连接节点创建流程</p>
      </div>
    </div>
    
    <div class="flex-1 p-6 overflow-auto bg-gray-100">
      <div
        class="min-h-[600px] min-w-[800px] relative"
        :class="{ 'border-2 border-dashed border-primary': isDragOver }"
        @dragover.prevent="isDragOver = true"
        @dragleave="isDragOver = false"
        @drop="handleDrop"
        @click="handleCanvasClick"
      >
        <svg class="absolute inset-0 w-full h-full pointer-events-none">
          <defs>
            <marker
              id="arrowhead"
              markerWidth="10"
              markerHeight="7"
              refX="9"
              refY="3.5"
              orient="auto"
            >
              <polygon points="0 0, 10 3.5, 0 7" fill="#909399" />
            </marker>
          </defs>
          
          <template v-for="edge in edges" :key="edge.id">
            <line
              :x1="edge.x1"
              :y1="edge.y1"
              :x2="edge.x2"
              :y2="edge.y2"
              stroke="#909399"
              stroke-width="2"
              marker-end="url(#arrowhead)"
            />
          </template>
        </svg>
        
        <div
          v-for="node in nodes"
          :key="node.id"
          class="absolute cursor-move select-none"
          :style="{ left: node.x + 'px', top: node.y + 'px' }"
          :class="{
            'opacity-50': connectingFrom && connectingFrom.id === node.id
          }"
          @mousedown="startDragNode($event, node)"
          @click.stop="selectNode(node)"
        >
          <div
            class="relative px-4 py-3 rounded-lg shadow-md border-2 min-w-[120px] text-center transition"
            :class="getNodeClasses(node)"
          >
            <el-icon class="text-lg mb-1"><component :is="getNodeIcon(node.type)" /></el-icon>
            <div class="text-sm font-medium">{{ node.name }}</div>
            <div class="text-xs text-gray-500 mt-1">{{ getNodeTypeLabel(node.type) }}</div>
            
            <div
              v-if="node.type !== 'START'"
              class="absolute -left-3 top-1/2 -translate-y-1/2 w-5 h-5 bg-white border-2 border-gray-300 rounded-full cursor-pointer hover:border-primary hover:bg-blue-50 transition"
              @click.stop="startConnecting(node, 'input')"
            />
            
            <div
              v-if="node.type !== 'END'"
              class="absolute -right-3 top-1/2 -translate-y-1/2 w-5 h-5 bg-white border-2 border-gray-300 rounded-full cursor-pointer hover:border-primary hover:bg-blue-50 transition"
              @click.stop="startConnecting(node, 'output')"
            />
          </div>
          
          <div
            v-if="selectedNode?.id === node.id"
            class="absolute -top-8 left-1/2 -translate-x-1/2 flex gap-1"
          >
            <el-button type="primary" link size="small" @click.stop="deleteNode(node.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>
    
    <div
      v-if="selectedNode"
      class="w-80 bg-gray-50 border-l border-gray-200 p-4 overflow-y-auto"
    >
      <div class="flex items-center justify-between mb-4">
        <h3 class="text-sm font-medium text-gray-700">节点属性</h3>
        <el-button type="primary" link size="small" @click="selectedNode = null">
          关闭
        </el-button>
      </div>
      
      <el-form :model="selectedNode" label-position="top">
        <el-form-item label="节点名称">
          <el-input v-model="selectedNode.name" placeholder="请输入节点名称" />
        </el-form-item>
        
        <el-form-item label="节点类型">
          <el-input :value="getNodeTypeLabel(selectedNode.type)" disabled />
        </el-form-item>
        
        <template v-if="selectedNode.type === 'APPROVAL'">
          <el-divider content-position="left">审批配置</el-divider>
          
          <el-form-item label="审批人类型">
            <el-select v-model="selectedNode.assigneeType" placeholder="请选择审批人类型" style="width: 100%">
              <el-option label="指定用户" value="USER" />
              <el-option label="指定角色" value="ROLE" />
              <el-option label="部门主管" value="DEPARTMENT_HEAD" />
            </el-select>
          </el-form-item>
          
          <el-form-item v-if="selectedNode.assigneeType === 'USER'" label="指定审批人">
            <el-select v-model="selectedNode.assigneeId" placeholder="请选择审批人" style="width: 100%">
              <el-option label="审批人1" :value="1" />
              <el-option label="审批人2" :value="2" />
            </el-select>
          </el-form-item>
          
          <el-form-item v-if="selectedNode.assigneeType === 'ROLE'" label="指定角色">
            <el-select v-model="selectedNode.assigneeRole" placeholder="请选择角色" style="width: 100%">
              <el-option label="管理员" value="ROLE_ADMIN" />
              <el-option label="审批人" value="ROLE_APPROVER" />
            </el-select>
          </el-form-item>
        </template>
        
        <template v-if="selectedNode.type === 'CONDITION'">
          <el-divider content-position="left">条件配置</el-divider>
          
          <div class="space-y-3 mb-4">
            <div
              v-for="(condition, index) in selectedNode.conditions"
              :key="index"
              class="p-3 bg-white rounded border border-gray-200"
            >
              <div class="flex items-center gap-2 mb-2">
                <span class="text-xs text-gray-500">条件 {{ index + 1 }}</span>
                <el-button
                  type="danger"
                  link
                  size="small"
                  @click="selectedNode.conditions!.splice(index, 1)"
                >
                  删除
                </el-button>
              </div>
              
              <div class="flex items-center gap-2">
                <el-select v-model="condition.fieldId" placeholder="字段" size="small" style="flex: 1">
                  <el-option label="金额" value="amount" />
                  <el-option label="天数" value="days" />
                  <el-option label="类型" value="type" />
                </el-select>
                <el-select v-model="condition.operator" placeholder="操作符" size="small" style="width: 80px">
                  <el-option label=">" value=">" />
                  <el-option label="<" value="<" />
                  <el-option label=">=" value=">=" />
                  <el-option label="<=" value="<=" />
                  <el-option label="==" value="==" />
                  <el-option label="!=" value="!=" />
                </el-select>
                <el-input v-model="condition.value" placeholder="值" size="small" style="width: 80px" />
              </div>
            </div>
          </div>
          
          <el-button type="primary" link size="small" @click="addCondition">
            <el-icon><Plus /></el-icon> 添加条件
          </el-button>
        </template>
      </el-form>
    </div>
    
    <div
      v-else
      class="w-80 bg-gray-50 border-l border-gray-200 p-4 overflow-y-auto"
    >
      <div class="flex flex-col items-center justify-center h-full text-gray-400">
        <el-icon class="text-4xl mb-2"><Edit /></el-icon>
        <p class="text-sm">选择节点进行编辑</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue'
import { cloneDeep } from 'lodash-es'

interface WorkflowNode {
  id: string
  type: 'START' | 'APPROVAL' | 'CONDITION' | 'END'
  name: string
  x: number
  y: number
  assigneeType?: 'USER' | 'ROLE' | 'DEPARTMENT_HEAD'
  assigneeId?: number
  assigneeRole?: string
  conditions?: Array<{
    fieldId: string
    operator: string
    value: any
  }>
}

interface WorkflowEdge {
  id: string
  sourceId: string
  targetId: string
  x1: number
  y1: number
  x2: number
  y2: number
}

const props = defineProps<{
  modelValue: {
    nodes: WorkflowNode[]
    edges: WorkflowEdge[]
  }
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: { nodes: WorkflowNode[]; edges: WorkflowEdge[] }): void
}>()

const nodes = ref<WorkflowNode[]>([])
const edges = ref<WorkflowEdge[]>([])
const selectedNode = ref<WorkflowNode | null>(null)
const isDragOver = ref(false)
const connectingFrom = ref<{ node: WorkflowNode; side: string } | null>(null)

const nodeComponents = [
  { type: 'START' as const, label: '开始节点', icon: 'VideoPlay' },
  { type: 'APPROVAL' as const, label: '审批节点', icon: 'User' },
  { type: 'CONDITION' as const, label: '条件节点', icon: 'Share' },
  { type: 'END' as const, label: '结束节点', icon: 'CircleClose' }
]

watch(
  () => props.modelValue,
  (newVal) => {
    if (newVal) {
      nodes.value = cloneDeep(newVal.nodes || [])
      edges.value = cloneDeep(newVal.edges || [])
    }
  },
  { deep: true, immediate: true }
)

watch(
  [nodes, edges],
  () => {
    emit('update:modelValue', {
      nodes: cloneDeep(nodes.value),
      edges: cloneDeep(edges.value)
    })
  },
  { deep: true }
)

const generateId = (): string => {
  return `node_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
}

const getNodeTypeLabel = (type: string): string => {
  const map: Record<string, string> = {
    START: '开始',
    APPROVAL: '审批',
    CONDITION: '条件',
    END: '结束'
  }
  return map[type] || type
}

const getNodeIcon = (type: string): string => {
  const map: Record<string, string> = {
    START: 'VideoPlay',
    APPROVAL: 'User',
    CONDITION: 'Share',
    END: 'CircleClose'
  }
  return map[type] || 'Document'
}

const getNodeClasses = (node: WorkflowNode): Record<string, boolean> => {
  const base = {
    'bg-white border-gray-300': true,
    'border-primary': selectedNode?.id === node.id
  }
  
  const typeClasses: Record<string, Record<string, boolean>> = {
    START: { 'bg-green-50 border-green-300': true },
    APPROVAL: { 'bg-blue-50 border-blue-300': true },
    CONDITION: { 'bg-yellow-50 border-yellow-300': true },
    END: { 'bg-red-50 border-red-300': true }
  }
  
  return { ...base, ...(typeClasses[node.type] || {}) }
}

const handleDragStart = (event: DragEvent, type: string) => {
  event.dataTransfer?.setData('nodeType', type)
}

const handleDrop = (event: DragEvent) => {
  isDragOver.value = false
  const type = event.dataTransfer?.getData('nodeType') as WorkflowNode['type']
  if (!type) return
  
  const rect = (event.target as HTMLElement).getBoundingClientRect()
  const x = event.clientX - rect.left - 60
  const y = event.clientY - rect.top - 40
  
  const node: WorkflowNode = {
    id: generateId(),
    type: type,
    name: getDefaultNodeName(type),
    x: Math.max(0, x),
    y: Math.max(0, y)
  }
  
  if (type === 'CONDITION') {
    node.conditions = []
  }
  
  nodes.value.push(node)
}

const getDefaultNodeName = (type: string): string => {
  const map: Record<string, string> = {
    START: '开始',
    APPROVAL: '审批节点',
    CONDITION: '条件节点',
    END: '结束'
  }
  return map[type] || '节点'
}

const handleCanvasClick = () => {
  selectedNode.value = null
  connectingFrom.value = null
}

const selectNode = (node: WorkflowNode) => {
  selectedNode.value = node
}

const deleteNode = (nodeId: string) => {
  nodes.value = nodes.value.filter(n => n.id !== nodeId)
  edges.value = edges.value.filter(e => e.sourceId !== nodeId && e.targetId !== nodeId)
  if (selectedNode?.value?.id === nodeId) {
    selectedNode.value = null
  }
}

const startDragNode = (_event: MouseEvent, _node: WorkflowNode) => {
}

const startConnecting = (node: WorkflowNode, side: string) => {
  if (connectingFrom.value) {
    if (connectingFrom.value.side === 'output' && side === 'input' && connectingFrom.value.node.id !== node.id) {
      const edge: WorkflowEdge = {
        id: generateId(),
        sourceId: connectingFrom.value.node.id,
        targetId: node.id,
        x1: connectingFrom.value.node.x + 120,
        y1: connectingFrom.value.node.y + 40,
        x2: node.x,
        y2: node.y + 40
      }
      edges.value.push(edge)
    }
    connectingFrom.value = null
  } else {
    connectingFrom.value = { node, side }
  }
}

const addCondition = () => {
  if (selectedNode.value && selectedNode.value.type === 'CONDITION') {
    if (!selectedNode.value.conditions) {
      selectedNode.value.conditions = []
    }
    selectedNode.value.conditions.push({
      fieldId: '',
      operator: '>',
      value: ''
    })
  }
}

const getNodes = (): WorkflowNode[] => {
  return cloneDeep(nodes.value)
}

const getEdges = (): WorkflowEdge[] => {
  return cloneDeep(edges.value)
}

defineExpose({
  getNodes,
  getEdges
})
</script>
