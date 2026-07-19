<template>
  <div class="page">
    <div class="page-header"><h1 class="page-title">{{ editing ? '编辑谈话记录' : '新增谈话记录' }}</h1><el-button @click="$router.back()">返回</el-button></div>
    <div class="panel">
      <el-form :model="form" label-width="100px">
        <el-row :gutter="16">
          <el-col :xs="24" :md="12"><el-form-item label="学生"><el-select v-model="form.studentId" filterable style="width:100%" @change="applyStudent"><el-option v-for="s in students" :key="s.userId" :label="`${s.realName}（${s.studentNo}）`" :value="s.userId" /></el-select></el-form-item></el-col>
          <el-col v-if="auth.isAdmin" :xs="24" :md="12"><el-form-item label="谈话教师"><el-select v-model="form.teacherId" filterable style="width:100%"><el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" /></el-select></el-form-item></el-col>
          <el-col :xs="24" :md="12"><el-form-item label="标题"><el-input v-model="form.title" /></el-form-item></el-col>
          <el-col :xs="24" :md="12"><el-form-item label="类型"><el-select v-model="form.type" style="width:100%"><el-option v-for="t in types" :key="t" :label="t" :value="t" /></el-select></el-form-item></el-col>
          <el-col :xs="24" :md="12"><el-form-item label="开始时间"><el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width:100%" /></el-form-item></el-col>
          <el-col :xs="12" :md="6"><el-form-item label="时长"><el-input-number v-model="form.durationMinutes" :min="1" :max="600" /></el-form-item></el-col>
          <el-col :xs="12" :md="6"><el-form-item label="地点"><el-input v-model="form.location" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="参考模板"><el-select v-model="templateId" clearable style="width:100%" @change="useTemplate"><el-option v-for="t in templates" :key="t.id" :label="`${t.name}（${t.type}）`" :value="t.id" /></el-select></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="谈话要点"><el-input v-model="form.keyPoints" type="textarea" :rows="4" placeholder="输入关键词或实际谈话要点，生成器不会虚构未提供的事实" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="学生反馈"><el-input v-model="form.studentResponse" type="textarea" :rows="3" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="期望方向"><el-input v-model="expectedDirection" placeholder="例如：两周内完成学习计划并回访" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="记录生成"><el-button type="primary" :loading="generating" @click="generate">根据要点生成初稿</el-button><span class="muted ai-note">未配置大模型时自动使用内置模板，系统仍可正常工作</span></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="主要内容"><el-input v-model="form.mainContent" type="textarea" :rows="12" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="教师建议"><el-input v-model="form.teacherAdvice" type="textarea" :rows="4" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="后续安排"><el-input v-model="form.followUpPlan" type="textarea" :rows="3" /></el-form-item></el-col>
          <el-col :xs="24" :md="12"><el-form-item label="隐私级别"><el-radio-group v-model="form.privacyLevel"><el-radio value="NORMAL">普通</el-radio><el-radio value="SENSITIVE">敏感</el-radio></el-radio-group></el-form-item></el-col>
          <el-col :xs="24" :md="12"><el-form-item label="记录状态"><el-radio-group v-model="form.status"><el-radio value="DRAFT">草稿</el-radio><el-radio value="ARCHIVED">归档</el-radio></el-radio-group></el-form-item></el-col>
        </el-row>
        <el-divider content-position="left">可选：保存后创建回访任务</el-divider>
        <el-row :gutter="16">
          <el-col :xs="24" :md="8"><el-form-item label="回访日期"><el-date-picker v-model="followUp.dueDate" type="date" value-format="YYYY-MM-DD" /></el-form-item></el-col>
          <el-col :xs="24" :md="8"><el-form-item label="回访方式"><el-select v-model="followUp.method"><el-option label="面谈" value="面谈" /><el-option label="电话" value="电话" /><el-option label="线上联系" value="线上联系" /></el-select></el-form-item></el-col>
          <el-col :xs="24" :md="8"><el-form-item label="回访任务"><el-input v-model="followUp.content" /></el-form-item></el-col>
        </el-row>
        <div class="form-actions"><el-button @click="polish" :loading="polishing">润色主要内容</el-button><el-button type="primary" :loading="saving" @click="save">保存记录</el-button></div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import http, { dataOf } from '../api/http'

const auth=useAuthStore(), route=useRoute(), router=useRouter()
const students=ref([]), teachers=ref([]), templates=ref([]), templateId=ref(null)
const generating=ref(false), polishing=ref(false), saving=ref(false), expectedDirection=ref('')
const types=['学习','生活','就业','心理关怀','纪律','家庭','其他']
const now=()=>{ const d=new Date(); const p=n=>String(n).padStart(2,'0'); return `${d.getFullYear()}-${p(d.getMonth()+1)}-${p(d.getDate())}T${p(d.getHours())}:${p(d.getMinutes())}:00` }
const base=()=>({ studentId:null, teacherId:null, appointmentId:null, title:'', type:'学习', startTime:now(), durationMinutes:30, location:'办公室', keyPoints:'', mainContent:'', studentResponse:'', teacherAdvice:'', followUpPlan:'', privacyLevel:'NORMAL', status:'DRAFT', generatedByAi:false })
const form=reactive(base()), followUp=reactive({ dueDate:'', method:'面谈', content:'' })
const editing=computed(()=>!!route.params.id)
const selectedStudent=computed(()=>students.value.find(s=>s.userId===form.studentId))
function applyStudent(){ if(!form.title && selectedStudent.value) form.title=`与${selectedStudent.value.realName}谈心谈话记录` }
function useTemplate(id){ const t=templates.value.find(x=>x.id===id); if(t){ form.type=t.type; form.keyPoints=t.outline } }
async function loadBase(){
  students.value=dataOf(await http.get('/students'))
  templates.value=dataOf(await http.get('/templates'))
  if(auth.isAdmin) teachers.value=dataOf(await http.get('/users/teachers'))
  if(route.query.studentId) form.studentId=Number(route.query.studentId)
  if(route.query.appointmentId) form.appointmentId=Number(route.query.appointmentId)
  applyStudent()
}
async function loadRecord(){ const item=dataOf(await http.get(`/talks/${route.params.id}`)); Object.assign(form,item,{ appointmentId:item.appointmentId }); }
async function generate(){
  if(!form.studentId || !form.keyPoints) return ElMessage.warning('请先选择学生并填写谈话要点')
  generating.value=true
  try { const r=dataOf(await http.post('/ai/draft',{ studentId:form.studentId, studentName:selectedStudent.value?.realName, type:form.type, keyPoints:form.keyPoints, studentResponse:form.studentResponse, expectedDirection:expectedDirection.value })); Object.assign(form,{ mainContent:r.mainContent, studentResponse:r.studentResponse, teacherAdvice:r.teacherAdvice, followUpPlan:r.followUpPlan, generatedByAi:true }); ElMessage.success(r.externalAiUsed?'已使用外部 AI 生成':'已使用内置模板生成') } finally { generating.value=false }
}
async function polish(){ if(!form.mainContent) return ElMessage.warning('请先填写主要内容'); polishing.value=true; try{ form.mainContent=dataOf(await http.post('/ai/polish',{text:form.mainContent})).text } finally{ polishing.value=false } }
async function save(){
  if(!form.studentId || !form.title || !form.mainContent || !form.keyPoints) return ElMessage.warning('请完整填写学生、标题、要点和主要内容')
  saving.value=true
  try {
    const result=editing.value?dataOf(await http.put(`/talks/${route.params.id}`,form)):dataOf(await http.post('/talks',form))
    if(followUp.dueDate && followUp.content) await http.post('/follow-ups',{ talkRecordId:result.id, ...followUp })
    ElMessage.success('谈话记录已保存'); router.push('/talks')
  } finally { saving.value=false }
}
onMounted(async()=>{ await loadBase(); if(editing.value) await loadRecord() })
</script>
<style scoped>.ai-note{margin-left:12px;font-size:12px}.el-select{width:100%}</style>
