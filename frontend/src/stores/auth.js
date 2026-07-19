import { defineStore } from 'pinia'
import http, { dataOf } from '../api/http'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('talk-token') || '',
    user: JSON.parse(localStorage.getItem('talk-user') || 'null')
  }),
  getters: {
    role: state => state.user?.role,
    isAdmin: state => state.user?.role === 'ADMIN',
    isTeacher: state => state.user?.role === 'TEACHER',
    isStudent: state => state.user?.role === 'STUDENT'
  },
  actions: {
    async login(payload) {
      const result = dataOf(await http.post('/auth/login', payload))
      this.token = result.token
      this.user = result.user
      localStorage.setItem('talk-token', result.token)
      localStorage.setItem('talk-user', JSON.stringify(result.user))
    },
    async refresh() {
      if (!this.token) return
      this.user = dataOf(await http.get('/auth/me'))
      localStorage.setItem('talk-user', JSON.stringify(this.user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('talk-token')
      localStorage.removeItem('talk-user')
    }
  }
})
