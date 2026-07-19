import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import LoginView from '../views/LoginView.vue'
import MainLayout from '../layout/MainLayout.vue'

const routes = [
  { path: '/login', component: LoginView },
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: '', redirect: '/dashboard' },
      { path: 'dashboard', component: () => import('../views/DashboardView.vue') },
      { path: 'students', component: () => import('../views/StudentsView.vue') },
      { path: 'appointments', component: () => import('../views/AppointmentsView.vue') },
      { path: 'talks', component: () => import('../views/TalksView.vue') },
      { path: 'talks/new', component: () => import('../views/TalkEditorView.vue'), meta: { roles: ['ADMIN', 'TEACHER'] } },
      { path: 'talks/:id/edit', component: () => import('../views/TalkEditorView.vue'), meta: { roles: ['ADMIN', 'TEACHER'] } },
      { path: 'follow-ups', component: () => import('../views/FollowUpsView.vue') },
      { path: 'templates', component: () => import('../views/TemplatesView.vue'), meta: { roles: ['ADMIN', 'TEACHER'] } },
      { path: 'users', component: () => import('../views/UsersView.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'notifications', component: () => import('../views/NotificationsView.vue') }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach(async to => {
  const auth = useAuthStore()
  if (to.path === '/login') return auth.token ? '/dashboard' : true
  if (!auth.token) return '/login'
  if (!auth.user) {
    try { await auth.refresh() } catch { return '/login' }
  }
  const roles = to.meta.roles
  if (roles && !roles.includes(auth.role)) return '/dashboard'
  return true
})

export default router
