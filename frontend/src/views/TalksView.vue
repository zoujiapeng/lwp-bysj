<template>
  <div class="page">
    <div class="page-header"><h1 class="page-title">谈话记录</h1><el-button v-if="!auth.isStudent" type="primary" @click="$router.push('/talks/new')">新增谈话记录</el-button></div>
    <div class="filters">
      <el-input v-model="filters.keyword" placeholder="标题、学生或要点" clearable style="width:240px" @keyup.enter="load" />
      <el-select v-model="filters.type" placeholder="全部类型" clearable style="width:150px"><el-option v-for="t in types" :key="t" :label="t" :value="t" /></el-select>
      <el-button @click="load">查询</el-button>
    </div>
    <div class="panel">
      <el-table :data="items" empty-text="暂无谈话记录">
        <el-table-column prop="startTime" label="时间" min-width="160" />
        <el-table-column prop="studentName" label="学生" width="100" />
        <el-table-column prop="teacherName" label="教师" width="100" />
        <el-table-column prop="title" label="标题" min-width="190" />
        <el-table-column prop="type" label="类型" width="90" />
        <el-table-column prop="durationMinutes" label="时长" width="80"><template #default="s">{{ s.row.durationMinutes }} 分</template></el-table-column>
        <el-table-column label="状态" width="90"><template #default="s"><StatusTag :value="s.row.status" /></template></el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="s">
            <el-button link type="primary" @click="show(s.row)">查看</el-button>
            <el-button v-if="!auth.isStudent" link type="primary" @click="$router.push(`/talks/${s.row.id}/edit`)">编辑</el-button>
            <el-button link @click="download(s.row)">导出 Word</el-button>
            <el-button v-if="!auth.isStudent && s.row.status === 'DRAFT'" link type="danger" @click="remove(s.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-drawer v-model="detailVisible" title="谈话记录详情" size="50%">
      <template v-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="标题" :span="2">{{ detail.title }}</el-descriptions-item>
          <el-descriptions-item label="学生">{{ detail.studentName }}（{{ detail.studentNo }}）</el-descriptions-item>
          <el-descriptions-item label="教师">{{ detail.teacherName }}</el-descriptions-item>
          <el-descriptions-item label="时间">{{ detail.startTime }}</el-descriptions-item>
          <el-descriptions-item label="地点">{{ detail.location || '-' }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ detail.type }}</el-descriptions-item>
          <el-descriptions-item label="状态"><StatusTag :value="detail.status" /></el-descriptions-item>
        </el-descriptions>
        <h3>谈话要点</h3><div class="text-pre">{{ detail.keyPoints }}</div>
        <h3>主要内容</h3><div class="text-pre">{{ detail.mainContent }}</div>
        <h3>学生反馈</h3><div class="text-pre">{{ detail.studentResponse || '未填写' }}</div>
        <h3>教师建议</h3><div class="text-pre">{{ detail.teacherAdvice || '未填写' }}</div>
        <h3>后续安排</h3><div class="text-pre">{{ detail.followUpPlan || '未填写' }}</div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import http, { dataOf } from '../api/http'
import StatusTag from '../components/StatusTag.vue'
const auth = useAuthStore(), items = ref([]), detail = ref(null), detailVisible = ref(false)
const filters = reactive({ keyword:'', type:'' }), types = ['学习','生活','就业','心理关怀','纪律','家庭','其他']
async function load() { items.value = dataOf(await http.get('/talks', { params: filters })) }
async function show(row) { detail.value = dataOf(await http.get(`/talks/${row.id}`)); detailVisible.value = true }
async function remove(row) { await ElMessageBox.confirm('确定删除该草稿？'); await http.delete(`/talks/${row.id}`); ElMessage.success('已删除'); load() }
async function download(row) { const res = await http.get(`/reports/talk/${row.id}.docx`, { responseType:'blob' }); const a=document.createElement('a'); a.href=URL.createObjectURL(res.data); a.download=`谈话记录-${row.studentName}-${row.id}.docx`; a.click(); URL.revokeObjectURL(a.href) }
onMounted(load)
</script>
