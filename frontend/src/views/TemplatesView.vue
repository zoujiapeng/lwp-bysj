<template>
  <div class="page">
    <div class="page-header"><h1 class="page-title">谈话模板</h1><el-button v-if="auth.isAdmin" type="primary" @click="open()">新增模板</el-button></div>
    <div class="panel">
      <el-table :data="items" empty-text="暂无模板">
        <el-table-column prop="name" label="模板名称" min-width="180" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="outline" label="提纲" min-width="360" />
        <el-table-column label="启用" width="80"><template #default="s"><el-tag :type="s.row.enabled?'success':'info'">{{s.row.enabled?'是':'否'}}</el-tag></template></el-table-column>
        <el-table-column v-if="auth.isAdmin" label="操作" width="140"><template #default="s"><el-button link type="primary" @click="open(s.row)">编辑</el-button><el-button link type="danger" @click="remove(s.row)">删除</el-button></template></el-table-column>
      </el-table>
    </div>
    <el-dialog v-model="visible" :title="form.id?'编辑模板':'新增模板'" width="600px">
      <el-form label-width="80px"><el-form-item label="名称"><el-input v-model="form.name" /></el-form-item><el-form-item label="类型"><el-input v-model="form.type" /></el-form-item><el-form-item label="提纲"><el-input v-model="form.outline" type="textarea" :rows="7" /></el-form-item><el-form-item label="启用"><el-switch v-model="form.enabled" /></el-form-item></el-form>
      <template #footer><el-button @click="visible=false">取消</el-button><el-button type="primary" @click="save">保存</el-button></template>
    </el-dialog>
  </div>
</template>
<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import http,{dataOf} from '../api/http'
const auth=useAuthStore(),items=ref([]),visible=ref(false),form=reactive({id:null,name:'',type:'',outline:'',enabled:true})
async function load(){items.value=dataOf(await http.get('/templates',{params:{enabledOnly:!auth.isAdmin}}))}
function open(row){Object.assign(form,row||{id:null,name:'',type:'',outline:'',enabled:true});visible.value=true}
async function save(){form.id?await http.put(`/templates/${form.id}`,form):await http.post('/templates',form);ElMessage.success('保存成功');visible.value=false;load()}
async function remove(row){await ElMessageBox.confirm('确定删除模板？');await http.delete(`/templates/${row.id}`);load()}
onMounted(load)
</script>
