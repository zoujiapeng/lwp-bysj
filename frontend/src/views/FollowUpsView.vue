<template>
  <div class="page">
    <div class="page-header"><h1 class="page-title">回访任务</h1><el-button v-if="!auth.isStudent" type="primary" @click="openCreate">新增回访</el-button></div>
    <div class="filters"><el-select v-model="status" placeholder="全部状态" clearable style="width:160px" @change="load"><el-option label="待回访" value="PENDING" /><el-option label="已完成" value="COMPLETED" /><el-option label="已取消" value="CANCELLED" /></el-select></div>
    <div class="panel">
      <el-table :data="items" empty-text="暂无回访任务" :row-class-name="rowClass">
        <el-table-column prop="dueDate" label="计划日期" width="120" />
        <el-table-column prop="studentName" label="学生" width="100" />
        <el-table-column prop="talkTitle" label="来源谈话" min-width="180" />
        <el-table-column prop="method" label="方式" width="100" />
        <el-table-column prop="content" label="任务内容" min-width="220" />
        <el-table-column prop="result" label="回访结果" min-width="220" show-overflow-tooltip />
        <el-table-column label="状态" width="90"><template #default="s"><StatusTag :value="s.row.status" /></template></el-table-column>
        <el-table-column v-if="!auth.isStudent" label="操作" width="110" fixed="right"><template #default="s"><el-button v-if="s.row.status==='PENDING'" link type="primary" @click="openComplete(s.row)">完成回访</el-button></template></el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="createVisible" title="新增回访任务" width="600px">
      <el-form label-width="90px">
        <el-form-item label="谈话记录"><el-select v-model="createForm.talkRecordId" filterable style="width:100%"><el-option v-for="t in talks" :key="t.id" :label="`${t.studentName} - ${t.title}`" :value="t.id" /></el-select></el-form-item>
        <el-form-item label="回访日期"><el-date-picker v-model="createForm.dueDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="回访方式"><el-select v-model="createForm.method"><el-option label="面谈" value="面谈" /><el-option label="电话" value="电话" /><el-option label="线上联系" value="线上联系" /></el-select></el-form-item>
        <el-form-item label="任务内容"><el-input v-model="createForm.content" type="textarea" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="createVisible=false">取消</el-button><el-button type="primary" @click="create">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="completeVisible" title="填写回访结果" width="560px">
      <el-form label-width="80px"><el-form-item label="结果"><el-input v-model="completeForm.result" type="textarea" :rows="6" /></el-form-item><el-form-item label="状态"><el-radio-group v-model="completeForm.status"><el-radio value="COMPLETED">已完成</el-radio><el-radio value="CANCELLED">取消</el-radio></el-radio-group></el-form-item></el-form>
      <template #footer><el-button @click="completeVisible=false">取消</el-button><el-button type="primary" @click="complete">保存</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import http, { dataOf } from '../api/http'
import StatusTag from '../components/StatusTag.vue'
const auth=useAuthStore(), items=ref([]), talks=ref([]), status=ref(''), createVisible=ref(false), completeVisible=ref(false), current=ref(null)
const createForm=reactive({talkRecordId:null,dueDate:'',method:'面谈',content:''}), completeForm=reactive({result:'',status:'COMPLETED'})
async function load(){ items.value=dataOf(await http.get('/follow-ups',{params:{status:status.value||undefined}})) }
async function openCreate(){ talks.value=dataOf(await http.get('/talks')); Object.assign(createForm,{talkRecordId:null,dueDate:'',method:'面谈',content:''}); createVisible.value=true }
async function create(){ await http.post('/follow-ups',createForm); ElMessage.success('回访任务已创建'); createVisible.value=false; load() }
function openComplete(row){ current.value=row; Object.assign(completeForm,{result:'',status:'COMPLETED'}); completeVisible.value=true }
async function complete(){ await http.put(`/follow-ups/${current.value.id}/complete`,completeForm); ElMessage.success('回访已更新'); completeVisible.value=false; load() }
function rowClass({row}){ return row.overdue?'overdue-row':'' }
onMounted(load)
</script>
<style>.el-table .overdue-row{--el-table-tr-bg-color:#fff4f4}</style>
