import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { getToken } from '@/utils/auth'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/auth/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '仪表盘', icon: 'Odometer' }
      },
      {
        path: 'form-templates',
        name: 'FormTemplates',
        component: () => import('@/views/form/FormTemplateList.vue'),
        meta: { title: '表单模板', icon: 'Document', roles: ['ROLE_ADMIN'] }
      },
      {
        path: 'form-templates/create',
        name: 'FormTemplateCreate',
        component: () => import('@/views/form/FormTemplateDesigner.vue'),
        meta: { title: '新建表单模板', icon: 'Edit', roles: ['ROLE_ADMIN'], hidden: true }
      },
      {
        path: 'form-templates/:id/edit',
        name: 'FormTemplateEdit',
        component: () => import('@/views/form/FormTemplateDesigner.vue'),
        meta: { title: '编辑表单模板', icon: 'Edit', roles: ['ROLE_ADMIN'], hidden: true }
      },
      {
        path: 'form-submit',
        name: 'FormSubmit',
        component: () => import('@/views/form/FormSubmit.vue'),
        meta: { title: '表单提交', icon: 'EditPen' }
      },
      {
        path: 'form-submit/:templateId',
        name: 'FormSubmitDetail',
        component: () => import('@/views/form/FormSubmitDetail.vue'),
        meta: { title: '填写表单', icon: 'EditPen', hidden: true }
      },
      {
        path: 'my-forms',
        name: 'MyForms',
        component: () => import('@/views/form/MyForms.vue'),
        meta: { title: '我的表单', icon: 'List' }
      },
      {
        path: 'workflow-definitions',
        name: 'WorkflowDefinitions',
        component: () => import('@/views/workflow/WorkflowDefinitionList.vue'),
        meta: { title: '流程定义', icon: 'Connection', roles: ['ROLE_ADMIN'] }
      },
      {
        path: 'workflow-definitions/create',
        name: 'WorkflowDefinitionCreate',
        component: () => import('@/views/workflow/WorkflowDesigner.vue'),
        meta: { title: '新建流程定义', icon: 'Edit', roles: ['ROLE_ADMIN'], hidden: true }
      },
      {
        path: 'workflow-definitions/:id/edit',
        name: 'WorkflowDefinitionEdit',
        component: () => import('@/views/workflow/WorkflowDesigner.vue'),
        meta: { title: '编辑流程定义', icon: 'Edit', roles: ['ROLE_ADMIN'], hidden: true }
      },
      {
        path: 'tasks',
        name: 'Tasks',
        component: () => import('@/views/task/TaskCenter.vue'),
        meta: { title: '任务中心', icon: 'TodoList', roles: ['ROLE_APPROVER', 'ROLE_ADMIN'] }
      },
      {
        path: 'tasks/:taskId',
        name: 'TaskDetail',
        component: () => import('@/views/task/TaskDetail.vue'),
        meta: { title: '审批详情', icon: 'View', roles: ['ROLE_APPROVER', 'ROLE_ADMIN'], hidden: true }
      },
      {
        path: 'query',
        name: 'Query',
        component: () => import('@/views/query/DataQuery.vue'),
        meta: { title: '数据查询', icon: 'Search' }
      },
      {
        path: 'departments',
        name: 'Departments',
        component: () => import('@/views/system/DepartmentManage.vue'),
        meta: { title: '部门管理', icon: 'OfficeBuilding', roles: ['ROLE_ADMIN'] }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/system/UserManage.vue'),
        meta: { title: '用户管理', icon: 'User', roles: ['ROLE_ADMIN'] }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, _from, next) => {
  document.title = `${to.meta.title || 'FormFlow'} - 动态表单与工作流审批系统`
  
  const token = getToken()
  const requiresAuth = to.meta.requiresAuth !== false
  
  if (requiresAuth && !token) {
    next('/login')
  } else if (!requiresAuth && token) {
    if (to.path === '/login' || to.path === '/register') {
      next('/dashboard')
    } else {
      next()
    }
  } else {
    next()
  }
})

export default router
