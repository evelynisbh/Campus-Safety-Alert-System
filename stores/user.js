import { defineStore } from 'pinia'
import { login, getUserInfo, logout } from '@/api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userInfo: null
  }),
  
  actions: {
    async loginAction(loginData) {
      try {
        const res = await login(loginData)
        this.token = res.data.token
        localStorage.setItem('token', res.data.token)
        return Promise.resolve()
      } catch (error) {
        return Promise.reject(error)
      }
    },

    async getUserInfoAction() {
      try {
        const res = await getUserInfo()
        this.userInfo = res.data
        return Promise.resolve(res.data)
      } catch (error) {
        return Promise.reject(error)
      }
    },

    async logoutAction() {
      try {
        await logout()
        this.token = ''
        this.userInfo = null
        localStorage.removeItem('token')
        return Promise.resolve()
      } catch (error) {
        return Promise.reject(error)
      }
    }
  }
}) 