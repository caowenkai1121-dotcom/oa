import { defineStore } from 'pinia'
import { login, getUserInfo, getMenus } from '@/api/auth'
import router from '@/router'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userId: null,
    username: '',
    realName: '',
    avatar: '',
    userType: null,
    deptId: null,
    permissions: [],
    roles: [],
    menus: []
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.userType === 3,
    isDeptManager: (state) => state.userType === 2
  },

  actions: {
    // 登录
    async login(loginData) {
      const res = await login(loginData)
      this.setToken(res.data.token)
      await this.getUserInfo()
      return res
    },

    // 获取用户信息
    async getUserInfo() {
      try {
        const res = await getUserInfo()
        this.userId = res.data.userId
        this.username = res.data.username
        this.realName = res.data.realName
        this.avatar = res.data.avatar
        this.userType = res.data.userType
        this.deptId = res.data.deptId
        this.permissions = res.data.permissions || []
        this.roles = res.data.roles || []

        // 获取菜单
        const menuRes = await getMenus()
        this.menus = menuRes.data.menus || []
      } catch (error) {
        this.logout()
        throw error
      }
    },

    // 设置Token
    setToken(token) {
      this.token = token
      localStorage.setItem('token', token)
    },

    // 登出
    logout() {
      this.token = ''
      this.userId = null
      this.username = ''
      this.realName = ''
      this.avatar = ''
      this.userType = null
      this.deptId = null
      this.permissions = []
      this.roles = []
      this.menus = []
      localStorage.removeItem('token')
      router.push('/login')
    },

    // 检查权限
    hasPermission(permission) {
      return this.permissions.includes(permission) || this.isAdmin
    }
  }
})
