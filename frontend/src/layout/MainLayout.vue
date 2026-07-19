<template>
  <el-container class="shell">
    <el-aside :width="collapsed ? '64px' : '210px'" class="sidebar">
      <div class="brand" @click="collapsed = !collapsed">{{ collapsed ? '谈' : '谈心谈话系统' }}</div>
      <el-menu router :default-active="$route.path" class="menu" :collapse="collapsed">
        <el-menu-item index="/dashboard">工作台</el-menu-item>
        <el-menu-item index="/students">学生档案</el-menu-item>
        <el-menu-item index="/appointments">谈话预约</el-menu-item>
        <el-menu-item index="/talks">谈话记录</el-menu-item>
        <el-menu-item index="/follow-ups">回访任务</el-menu-item>
        <el-menu-item v-if="!auth.isStudent" index="/templates">谈话模板</el-menu-item>
        <el-menu-item v-if="auth.isAdmin" index="/users">用户管理</el-menu-item>
        <el-menu-item index="/notifications">
          通知 <el-badge v-if="unread" :value="unread" class="notice-badge" />
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="topbar">
        <div class="muted">{{ roleName }}</div>
        <el-dropdown @command="onCommand">
          <span class="user-name">{{ auth.user?.realName }} ▾</span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="password">修改密码</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main"><router-view /></el-main>
    </el-container>
    <el-dialog v-model="passwordVisible" title="修改密码" width="420px">
      <el-form label-width="90px">
        <el-form-item label="原密码"><el-input v-model="passwordForm.oldPassword" type="password" show-password /></el-form-item>
        <el-form-item label="新密码"><el-input v-model="passwordForm.newPassword" type="password" show-password /></el-form-item>
      </el-form>
      <template #footer><el-button @click="passwordVisible=false">取消</el-button><el-button type="primary" @click="changePassword">保存</el-button></template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'
import http, { dataOf } from '../api/http'
import { ElMessage } from 'element-plus'

const auth = useAuthStore()
const router = useRouter()
const collapsed = ref(false)
const unread = ref(0)
const passwordVisible = ref(false)
const passwordForm = reactive({ oldPassword: '', newPassword: '' })
const roleName = computed(() => ({ ADMIN: '管理员端', TEACHER: '教师端', STUDENT: '学生端' }[auth.role] || ''))

async function loadUnread() {
  try { unread.value = dataOf(await http.get('/notifications/unread-count')).count } catch { unread.value = 0 }
}
function onCommand(command) {
  if (command === 'password') { Object.assign(passwordForm, { oldPassword: '', newPassword: '' }); passwordVisible.value = true }
  if (command === 'logout') {
    auth.logout()
    router.replace('/login')
  }
}
async function changePassword() {
  if (passwordForm.newPassword.length < 6) return ElMessage.warning('新密码至少 6 位')
  await http.put('/auth/change-password', passwordForm)
  ElMessage.success('密码修改成功，请重新登录')
  passwordVisible.value = false
  auth.logout()
  router.replace('/login')
}
onMounted(loadUnread)
</script>

<style scoped>
.shell { min-height: 100vh; }
.sidebar { background: #fff; border-right: 1px solid #e5e7eb; transition: width .2s; overflow: hidden; }
.brand { height: 60px; display: flex; align-items: center; justify-content: center; font-weight: 600; border-bottom: 1px solid #e5e7eb; cursor: pointer; white-space: nowrap; }
.menu { border-right: 0; }
.topbar { height: 60px; background: #fff; border-bottom: 1px solid #e5e7eb; display: flex; align-items: center; justify-content: space-between; }
.user-name { cursor: pointer; }
.main { padding: 0; }
.notice-badge { margin-left: 8px; }
@media (max-width: 720px) { .sidebar { width: 64px !important; } .brand { font-size: 0; } .brand::after { content: '谈'; font-size: 16px; } }
</style>
