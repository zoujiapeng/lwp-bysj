<template>
  <div class="page">
    <div class="page-header"><h1 class="page-title">谈话预约</h1><el-button type="primary" @click="openCreate">发起预约</el-button></div>
    <div class="filters"><el-select v-model="status" placeholder="全部状态" clearable style="width:160px" @change="load"><el-option v-for="s in statuses" :key="s" :label="statusName[s]" :value="s" /></el-select></div>
    <div class="panel">
      <el-table :data="items" empty-text="暂无预约">
        <el-table-column prop="studentName" label="学生" width="100" />
        <el-table-column prop="teacherName" label="教师" width="100" />
        <el-table-column prop="topic" label="主题" min-width="160" />
        <el-table-column prop="reason" label="原因" min-width="220" show-overflow-tooltip />
        <el-table-column prop="preferredStart" label="期望时间" min-width="160" />
        <el-table-column prop="scheduledStart" label="安排时间" min-width="160" />
        <el-table-column label="紧急" width="80"><template #default="s"><StatusTag :value="s.row.urgency" /></template></el-table-column>
        <el-table-column label="状态" width="90"><template #default="s"><StatusTag :value="s.row.status" /></template></el-table-column>
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="s">
            <template v-if="!auth.isStudent && s.row.status === 'PENDING'">
              <el-button link type="primary" @click="openAction(s.row, 'ACCEPTED')">接受</el-button>
              <el-button link type="danger" @click="openAction(s.row, 'REJECTED')">拒绝</el-button>
            </template>
            <el-button v-if="!auth.isStudent && s.row.status === 'ACCEPTED'" link type="primary" @click="newTalk(s.row)">登记谈话</el-button>
            <el-button v-if="auth.isStudent && ['PENDING','ACCEPTED'].includes(s.row.status)" link type="danger" @click="cancel(s.row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="createVisible" title="发起谈话预约" width="600px">
      <el-form label-width="90px">
        <el-form-item v-if="!auth.isStudent" label="学生"><el-select v-model="form.studentId" filterable><el-option v-for="s in students" :key="s.userId" :label="`${s.realName}（${s.studentNo}）`" :value="s.userId" /></el-select></el-form-item>
        <el-form-item label="预约教师"><el-select v-model="form.teacherId" clearable filterable><el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" /></el-select></el-form-item>
        <el-form-item label="主题"><el-input v-model="form.topic" /></el-form-item>
        <el-form-item label="原因"><el-input v-model="form.reason" type="textarea" :rows="4" /></el-form-item>
        <el-form-item label="期望时间"><el-date-picker v-model="form.preferredStart" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
        <el-form-item label="期望地点"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="紧急程度"><el-radio-group v-model="form.urgency"><el-radio value="NORMAL">普通</el-radio><el-radio value="URGENT">紧急</el-radio></el-radio-group></el-form-item>
      </el-form>
      <template #footer><el-button @click="createVisible=false">取消</el-button><el-button type="primary" @click="create">提交</el-button></template>
    </el-dialog>

    <el-dialog v-model="actionVisible" :title="actionForm.status === 'ACCEPTED' ? '接受预约' : '拒绝预约'" width="520px">
      <el-form label-width="90px">
        <el-form-item v-if="auth.isAdmin && actionForm.status === 'ACCEPTED'" label="负责教师"><el-select v-model="actionForm.teacherId" filterable style="width:100%"><el-option v-for="t in teachers" :key="t.id" :label="t.realName" :value="t.id" /></el-select></el-form-item>
        <el-form-item v-if="actionForm.status === 'ACCEPTED'" label="安排时间"><el-date-picker v-model="actionForm.scheduledStart" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" /></el-form-item>
        <el-form-item v-if="actionForm.status === 'ACCEPTED'" label="地点"><el-input v-model="actionForm.location" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="actionForm.teacherRemark" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="actionVisible=false">取消</el-button><el-button type="primary" @click="submitAction">确认</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import http, { dataOf } from '../api/http'
import StatusTag from '../components/StatusTag.vue'

const auth = useAuthStore(), router = useRouter()
const items = ref([]), students = ref([]), teachers = ref([]), status = ref('')
const createVisible = ref(false), actionVisible = ref(false), current = ref(null)
const statuses = ['PENDING','ACCEPTED','REJECTED','COMPLETED','CANCELLED']
const statusName = { PENDING:'待处理', ACCEPTED:'已接受', REJECTED:'已拒绝', COMPLETED:'已完成', CANCELLED:'已取消' }
const fresh = () => ({ studentId:null, teacherId:null, topic:'', reason:'', preferredStart:'', location:'', urgency:'NORMAL' })
const form = reactive(fresh()), actionForm = reactive({ status:'ACCEPTED', teacherId:null, scheduledStart:'', location:'', teacherRemark:'' })
async function load() { items.value = dataOf(await http.get('/appointments', { params: { status: status.value || undefined } })) }
async function openCreate() {
  Object.assign(form, fresh()); createVisible.value = true
  if (!auth.isStudent && !students.value.length) students.value = dataOf(await http.get('/students'))
  if (!teachers.value.length) teachers.value = dataOf(await http.get('/users/teachers'))
}
async function create() { await http.post('/appointments', form); ElMessage.success('预约已提交'); createVisible.value=false; load() }
async function openAction(row, next) { current.value=row; if(auth.isAdmin && !teachers.value.length) teachers.value=dataOf(await http.get('/users/teachers')); Object.assign(actionForm,{ status:next, teacherId:row.teacherId || null, scheduledStart:row.preferredStart || '', location:row.location || '', teacherRemark:'' }); actionVisible.value=true }
async function submitAction() { await http.put(`/appointments/${current.value.id}/status`, actionForm); ElMessage.success('状态已更新'); actionVisible.value=false; load() }
async function cancel(row) { await ElMessageBox.confirm('确定取消该预约？'); await http.put(`/appointments/${row.id}/status`, { status:'CANCELLED' }); load() }
function newTalk(row) { router.push({ path:'/talks/new', query:{ studentId:row.studentId, appointmentId:row.id } }) }
onMounted(load)
</script>
