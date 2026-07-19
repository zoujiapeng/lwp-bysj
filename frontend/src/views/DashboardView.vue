<template>
  <div class="page">
    <div class="page-header"><h1 class="page-title">工作台</h1><el-button @click="load">刷新</el-button></div>
    <div class="metric-grid">
      <div v-for="(value, key) in dashboard.metrics" :key="key" class="metric">
        <div class="metric-label">{{ metricNames[key] || key }}</div>
        <div class="metric-value">{{ value }}</div>
      </div>
    </div>
    <div class="panel">
      <h2 class="panel-title">近期预约</h2>
      <el-table :data="dashboard.recentAppointments" empty-text="暂无预约">
        <el-table-column prop="studentName" label="学生" width="110" />
        <el-table-column prop="topic" label="主题" min-width="180" />
        <el-table-column prop="scheduledStart" label="安排时间" min-width="160" />
        <el-table-column label="状态" width="90"><template #default="s"><StatusTag :value="s.row.status" /></template></el-table-column>
      </el-table>
    </div>
    <div class="panel">
      <h2 class="panel-title">七日内回访</h2>
      <el-table :data="dashboard.dueFollowUps" empty-text="暂无待办">
        <el-table-column prop="studentName" label="学生" width="110" />
        <el-table-column prop="content" label="任务" min-width="220" />
        <el-table-column prop="dueDate" label="计划日期" width="120" />
        <el-table-column label="状态" width="90"><template #default="s"><StatusTag :value="s.row.status" /></template></el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import http, { dataOf } from '../api/http'
import StatusTag from '../components/StatusTag.vue'
const dashboard = reactive({ metrics: {}, recentAppointments: [], dueFollowUps: [] })
const metricNames = { students: '学生总数', teachers: '教师总数', pendingAppointments: '待处理预约', monthlyTalks: '本月谈话', pendingFollowUps: '待回访', appointments: '我的预约', talks: '谈话记录' }
async function load() { Object.assign(dashboard, dataOf(await http.get('/dashboard'))) }
onMounted(load)
</script>
