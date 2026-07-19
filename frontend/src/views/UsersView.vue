<template>
  <div class="page">
    <div class="page-header"><h1 class="page-title">用户管理</h1><el-button type="primary" @click="open()">新增教师或管理员</el-button></div>
    <div class="filters"><el-input v-model="keyword" placeholder="用户名或姓名" clearable style="width:220px" @keyup.enter="load" /><el-select v-model="role" clearable placeholder="全部角色" style="width:140px"><el-option label="管理员" value="ADMIN" /><el-option label="教师" value="TEACHER" /><el-option label="学生" value="STUDENT" /></el-select><el-button @click="load">查询</el-button></div>
    <div class="panel"><el-table :data="items"><el-table-column prop="username" label="用户名" width="130" /><el-table-column prop="realName" label="姓名" width="110" /><el-table-column prop="role" label="角色" width="100" /><el-table-column prop="department" label="部门" min-width="160" /><el-table-column prop="phone" label="电话" width="140" /><el-table-column label="状态" width="90"><template #default="s"><el-tag :type="s.row.enabled?'success':'info'">{{s.row.enabled?'启用':'停用'}}</el-tag></template></el-table-column><el-table-column label="操作" width="90"><template #default="s"><el-button link type="primary" @click="open(s.row)">编辑</el-button></template></el-table-column></el-table></div>
    <el-dialog v-model="visible" :title="form.id?'编辑用户':'新增用户'" width="560px">
      <el-form label-width="90px"><el-form-item label="用户名"><el-input v-model="form.username" :disabled="!!form.id" /></el-form-item><el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item><el-form-item v-if="!form.id" label="角色"><el-radio-group v-model="form.role"><el-radio value="TEACHER">教师</el-radio><el-radio value="ADMIN">管理员</el-radio></el-radio-group></el-form-item><el-form-item label="部门"><el-input v-model="form.department" /></el-form-item><el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item><el-form-item :label="form.id?'新密码':'初始密码'"><el-input v-model="form.password" type="password" /></el-form-item><el-form-item v-if="form.id" label="启用"><el-switch v-model="form.enabled" /></el-form-item></el-form>
      <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http,{dataOf} from '../api/http'
const items=ref([]),keyword=ref(''),role=ref(''),visible=ref(false),form=reactive({id:null,username:'',password:'123456',realName:'',role:'TEACHER',department:'',phone:'',enabled:true})
async function load(){items.value=dataOf(await http.get('/users',{params:{keyword:keyword.value||undefined,role:role.value||undefined}}))}
function open(row){Object.assign(form,row?{...row,password:''}:{id:null,username:'',password:'123456',realName:'',role:'TEACHER',department:'',phone:'',enabled:true});visible.value=true}
async function save(){if(form.id){await http.put(`/users/${form.id}`,{realName:form.realName,department:form.department,phone:form.phone,enabled:form.enabled,newPassword:form.password||null})}else{await http.post('/users',form)}ElMessage.success('保存成功');visible.value=false;load()}
onMounted(load)
</script>
