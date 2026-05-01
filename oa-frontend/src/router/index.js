import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

NProgress.configure({ showSpinner: false })

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页', icon: 'HomeFilled' }
      }
    ]
  },
  // 系统管理
  {
    path: '/system',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/system/user',
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'user',
        name: 'User',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', icon: 'User', permission: 'system:user' }
      },
      {
        path: 'role',
        name: 'Role',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', icon: 'UserFilled', permission: 'system:role' }
      },
      {
        path: 'permission',
        name: 'Permission',
        component: () => import('@/views/system/permission/index.vue'),
        meta: { title: '权限管理', icon: 'Lock', permission: 'system:permission' }
      },
      {
        path: 'dept',
        name: 'Dept',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: '部门管理', icon: 'OfficeBuilding', permission: 'system:dept' }
      },
      {
        path: 'monitor/online',
        name: 'OnlineUsers',
        component: () => import('@/views/system/monitor/online.vue'),
        meta: { title: '在线用户', icon: 'UserFilled', permission: 'system:monitor' }
      },
      {
        path: 'log/operation',
        name: 'OperationLog',
        component: () => import('@/views/system/log/operation.vue'),
        meta: { title: '操作日志', icon: 'Document', permission: 'system:log' }
      }
    ]
  },
  // 流程审批
  {
    path: '/approval',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/approval/task',
    meta: { title: '流程审批', icon: 'DocumentChecked' },
    children: [
      {
        path: 'task',
        name: 'ApprovalTask',
        component: () => import('@/views/approval/task/index.vue'),
        meta: { title: '审批中心', icon: 'Tickets' }
      },
      {
        path: 'detail',
        name: 'ApprovalDetail',
        component: () => import('@/views/approval/detail/index.vue'),
        meta: { title: '审批详情', hidden: true }
      },
      {
        path: 'apply',
        name: 'ApprovalApply',
        component: () => import('@/views/approval/apply/index.vue'),
        meta: { title: '发起申请', icon: 'Plus' }
      },
      {
        path: 'flow',
        name: 'ApprovalFlow',
        component: () => import('@/views/approval/flow/index.vue'),
        meta: { title: '流程管理', icon: 'Share', permission: 'approval:flow' }
      },
      {
        path: 'flow/design',
        name: 'FlowDesign',
        component: () => import('@/views/approval/flow/design.vue'),
        meta: { title: '流程设计', hidden: true }
      },
      {
        path: 'monitor',
        name: 'ApprovalMonitor',
        component: () => import('@/views/approval/monitor/index.vue'),
        meta: { title: '流程监控', icon: 'DataLine', permission: 'approval:monitor' }
      },
      {
        path: 'agent',
        name: 'ApprovalAgent',
        component: () => import('@/views/approval/agent/index.vue'),
        meta: { title: '审批代理', icon: 'UserFilled' }
      },
      {
        path: 'statistics',
        name: 'ApprovalStatistics',
        component: () => import('@/views/approval/statistics/index.vue'),
        meta: { title: '审批统计', icon: 'DataAnalysis', permission: 'approval:statistics' }
      }
    ]
  },
  // 协同办公
  {
    path: '/office',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/office/schedule',
    meta: { title: '协同办公', icon: 'Connection' },
    children: [
      {
        path: 'schedule',
        name: 'Schedule',
        component: () => import('@/views/office/schedule/index.vue'),
        meta: { title: '日程管理', icon: 'Calendar' }
      },
      {
        path: 'task',
        name: 'Task',
        component: () => import('@/views/office/task/index.vue'),
        meta: { title: '任务管理', icon: 'List' }
      },
      {
        path: 'meeting',
        name: 'Meeting',
        component: () => import('@/views/office/meeting/index.vue'),
        meta: { title: '会议管理', icon: 'ChatDotRound' }
      },
      {
        path: 'meeting-room',
        name: 'MeetingRoom',
        component: () => import('@/views/office/meeting/room.vue'),
        meta: { title: '会议室预约', icon: 'OfficeBuilding' }
      },
      {
        path: 'file',
        name: 'File',
        component: () => import('@/views/office/file/index.vue'),
        meta: { title: '文件管理', icon: 'Folder' }
      },
      {
        path: 'file/detail/:id',
        name: 'FileDetail',
        component: () => import('@/views/office/file/detail.vue'),
        meta: { title: '文件详情', hidden: true }
      },
      {
        path: 'message',
        name: 'Message',
        component: () => import('@/views/office/message/index.vue'),
        meta: { title: '消息中心', icon: 'Message' }
      }
    ]
  },
  // 人事管理
  {
    path: '/hr',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/hr/attendance',
    meta: { title: '人事管理', icon: 'Avatar' },
    children: [
      {
        path: 'employee',
        name: 'Employee',
        component: () => import('@/views/hr/employee/index.vue'),
        meta: { title: '员工档案', icon: 'User' }
      },
      {
        path: 'attendance',
        name: 'Attendance',
        component: () => import('@/views/hr/attendance/index.vue'),
        meta: { title: '考勤管理', icon: 'Clock' }
      },
      {
        path: 'attendance/supplement',
        name: 'AttendanceSupplement',
        component: () => import('@/views/hr/attendance/supplement.vue'),
        meta: { title: '考勤补卡', hidden: true }
      },
      {
        path: 'roster',
        name: 'EmployeeRoster',
        component: () => import('@/views/hr/employee/roster.vue'),
        meta: { title: '员工花名册', icon: 'UserFilled' }
      },
      {
        path: 'salary',
        name: 'Salary',
        component: () => import('@/views/hr/salary/index.vue'),
        meta: { title: '薪资管理', icon: 'Money' }
      },
      {
        path: 'training',
        name: 'Training',
        component: () => import('@/views/hr/training/index.vue'),
        meta: { title: '培训管理', icon: 'Reading' }
      },
      // 调转离管理
      {
        path: 'transfer/entry',
        name: 'HrEntry',
        component: () => import('@/views/hr/transfer/entry/index.vue'),
        meta: { title: '入职管理', icon: 'UserFilled', permission: 'hr:entry' }
      },
      {
        path: 'transfer/regular',
        name: 'HrRegular',
        component: () => import('@/views/hr/transfer/regular/index.vue'),
        meta: { title: '转正管理', icon: 'Avatar', permission: 'hr:regular' }
      },
      {
        path: 'transfer/move',
        name: 'HrTransfer',
        component: () => import('@/views/hr/transfer/move/index.vue'),
        meta: { title: '调动管理', icon: 'Sort', permission: 'hr:transfer:apply' }
      },
      {
        path: 'transfer/resign',
        name: 'HrResign',
        component: () => import('@/views/hr/transfer/resign/index.vue'),
        meta: { title: '离职管理', icon: 'SwitchButton', permission: 'hr:resign' }
      }
    ]
  },
  // 公文管理
  {
    path: '/document',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/document/draft',
    meta: { title: '公文管理', icon: 'Document' },
    children: [
      {
        path: 'draft',
        name: 'Draft',
        component: () => import('@/views/document/draft/index.vue'),
        meta: { title: '公文起草', icon: 'Edit' }
      },
      {
        path: 'view',
        name: 'DocView',
        component: () => import('@/views/document/view/index.vue'),
        meta: { title: '公文查阅', icon: 'Reading' }
      }
    ]
  },
  // 财务管理
  {
    path: '/finance',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/finance/invoice',
    meta: { title: '财务管理', icon: 'Coin' },
    children: [
      {
        path: 'invoice',
        name: 'Invoice',
        component: () => import('@/views/finance/invoice/index.vue'),
        meta: { title: '发票管理', icon: 'Tickets' }
      },
      {
        path: 'ledger',
        name: 'Ledger',
        component: () => import('@/views/finance/ledger/index.vue'),
        meta: { title: '财务台账', icon: 'Notebook' }
      }
    ]
  },
  // 资产管理
  {
    path: '/asset',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/asset/main',
    meta: { title: '资产管理', icon: 'Box' },
    children: [
      {
        path: 'main',
        name: 'AssetMain',
        component: () => import('@/views/asset/main/index.vue'),
        meta: { title: '资产主数据', icon: 'Files' }
      },
      {
        path: 'record',
        name: 'AssetRecord',
        component: () => import('@/views/asset/record/index.vue'),
        meta: { title: '资产操作', icon: 'DocumentChecked' }
      }
    ]
  },
  // 数据统计
  {
    path: '/statistics',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/statistics/analysis',
    meta: { title: '数据统计', icon: 'DataAnalysis' },
    children: [
      {
        path: 'analysis',
        name: 'Analysis',
        component: () => import('@/views/statistics/analysis/index.vue'),
        meta: { title: '统计分析', icon: 'TrendCharts' }
      }
    ]
  },
  // 表单管理
  {
    path: '/form',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/form/template',
    meta: { title: '表单管理', icon: 'Tickets' },
    children: [
      {
        path: 'category',
        name: 'FormCategory',
        component: () => import('@/views/form/category/index.vue'),
        meta: { title: '表单分类', icon: 'Folder', permission: 'form:category' }
      },
      {
        path: 'template',
        name: 'FormTemplate',
        component: () => import('@/views/form/template/index.vue'),
        meta: { title: '表单模板', icon: 'Document', permission: 'form:template' }
      },
      {
        path: 'design',
        name: 'FormDesign',
        component: () => import('@/views/form/design/index.vue'),
        meta: { title: '表单设计', hidden: true }
      },
      {
        path: 'fill',
        name: 'FormFill',
        component: () => import('@/views/form/fill/index.vue'),
        meta: { title: '表单填报', hidden: true }
      },
      {
        path: 'detail',
        name: 'FormDetail',
        component: () => import('@/views/form/detail/index.vue'),
        meta: { title: '表单详情', hidden: true }
      },
      // 数据中心
      {
        path: 'mine',
        name: 'FormMine',
        component: () => import('@/views/form/mine/index.vue'),
        meta: { title: '我发起的', icon: 'User', permission: 'form:mine' }
      },
      {
        path: 'todo',
        name: 'FormTodo',
        component: () => import('@/views/form/todo/index.vue'),
        meta: { title: '待我审批', icon: 'Bell', permission: 'form:todo' }
      },
      {
        path: 'cc',
        name: 'FormCc',
        component: () => import('@/views/form/cc/index.vue'),
        meta: { title: '抄送我的', icon: 'Message', permission: 'form:cc' }
      },
      {
        path: 'list',
        name: 'FormList',
        component: () => import('@/views/form/list/index.vue'),
        meta: { title: '数据查询', icon: 'Search', permission: 'form:list' }
      },
      {
        path: 'statistics',
        name: 'FormStatistics',
        component: () => import('@/views/form/statistics/index.vue'),
        meta: { title: '数据统计', icon: 'TrendCharts', permission: 'form:statistics' }
      }
    ]
  },
  // 个人中心
  {
    path: '/profile',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/profile/info',
    meta: { title: '个人中心' },
    children: [
      {
        path: 'info',
        name: 'ProfileInfo',
        component: () => import('@/views/profile/info/index.vue'),
        meta: { title: '个人信息' }
      },
      {
        path: 'password',
        name: 'ProfilePassword',
        component: () => import('@/views/profile/password/index.vue'),
        meta: { title: '修改密码' }
      }
    ]
  },
  // 404
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 白名单路由
const whiteList = ['/login']

// 路由守卫
router.beforeEach(async (to, from, next) => {
  NProgress.start()
  document.title = to.meta.title ? `${to.meta.title} - 企业OA办公系统` : '企业OA办公系统'

  const userStore = useUserStore()
  const hasToken = userStore.token

  if (hasToken) {
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
    } else {
      // 检查是否有用户信息
      if (!userStore.userId) {
        try {
          await userStore.getUserInfo()
          // 检查权限
          if (to.meta?.permission && !userStore.hasPermission(to.meta.permission)) {
            next({ path: '/dashboard' })
            NProgress.done()
          } else {
            next()
          }
        } catch (error) {
          userStore.logout()
          next(`/login?redirect=${to.path}`)
          NProgress.done()
        }
      } else {
        // 检查权限
        if (to.meta?.permission && !userStore.hasPermission(to.meta.permission)) {
          next({ path: '/dashboard' })
          NProgress.done()
        } else {
          next()
        }
      }
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next(`/login?redirect=${to.path}`)
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})

export default router
