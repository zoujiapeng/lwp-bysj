<template>
  <div class="login-page">
    <div class="login-box">
      <h1>师生谈心谈话记录生成系统</h1>
      <p class="muted">预约、记录、回访和材料导出统一管理</p>
      <el-form label-position="top" @keyup.enter="submit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password autocomplete="current-password" />
        </el-form-item>
        <el-button type="primary" :loading="loading" class="login-button" @click="submit">登录</el-button>
      </el-form>
      <div class="demo muted">演示：admin/admin123　teacher/teacher123　student/student123</div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const router = useRouter()
const loading = ref(false)
const form = reactive({ username: 'teacher', password: 'teacher123' })
async function submit() {
  if (!form.username || !form.password) return ElMessage.warning('请输入用户名和密码')
  loading.value = true
  try {
    await auth.login(form)
    router.replace('/dashboard')
  } finally { loading.value = false }
}
</script>

<style scoped>
.login-page { min-height: 100vh; display: grid; place-items: center; padding: 20px; background: #eef2f7; }
.login-box { width: 100%; max-width: 420px; background: white; border: 1px solid #dfe3e8; border-radius: 8px; padding: 30px; }
h1 { margin: 0 0 8px; font-size: 22px; }
.login-button { width: 100%; }
.demo { margin-top: 18px; font-size: 12px; line-height: 1.7; }
</style>
