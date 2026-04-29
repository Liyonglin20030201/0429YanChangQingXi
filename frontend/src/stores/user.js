import { defineStore } from 'pinia'
import request from '@/utils/request'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null'),
    roles: [],
    permissions: []
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.userInfo?.realName || state.userInfo?.username || ''
  },

  actions: {
    async login(loginForm) {
      const res = await request.post('/auth/login', loginForm)
      this.token = res.data.token
      this.userInfo = {
        userId: res.data.userId,
        username: res.data.username,
        realName: res.data.realName,
        avatar: res.data.avatar
      }
      this.roles = res.data.roles || []
      this.permissions = res.data.permissions || []
      
      localStorage.setItem('token', res.data.token)
      localStorage.setItem('userInfo', JSON.stringify(this.userInfo))
      
      return res
    },

    async getUserInfo() {
      try {
        const res = await request.get('/auth/info')
        this.userInfo = res.data
        localStorage.setItem('userInfo', JSON.stringify(res.data))
        return res
      } catch (error) {
        this.logout()
        throw error
      }
    },

    async logout() {
      try {
        await request.post('/auth/logout')
      } catch (error) {
        console.error('登出接口调用失败:', error)
      } finally {
        this.token = ''
        this.userInfo = null
        this.roles = []
        this.permissions = []
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
      }
    }
  }
})
