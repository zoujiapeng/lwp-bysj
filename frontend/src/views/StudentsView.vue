<template>
  <div class="page">
    <div class="page-header">
      <h1 class="page-title">学生档案</h1>
      <div v-if="!auth.isStudent">
        <el-button v-if="auth.isAdmin" @click="importVisible = true">Excel 导入</el-button>
        <el-button type="primary" @click="openCreate">新增学生</el-button>
      </div>
    </div>
    <div class="filters">
      <el-input v-model="filters.keyword" placeholder="姓名或学号" clearable style="width:220px" @keyup.enter="load" />
      <el-input v-model="filters.className" placeholder="班级" clearable style="width:200px" @keyup.enter="load" />
      <el-select v-model="filters.focusLevel" placeholder="关注级别" clearable style="width:150px">
        <el-option label="普通" value="NORMAL" /><el-option label="重点关注" value="FOCUS" />
      </el-select>
      <el-button @click="load">查询</el-button>
    </div>
    <div class="panel">
      <el-table :data="items" empty-text="暂无学生档案">
        <el-table-column prop="studentNo" label="学号" width="130" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="college" label="学院" min-width="140" />
        <el-table-column prop="major" label="专业" min-width="130" />
        <el-table-column prop="className" label="班级" min-width="150" />
        <el-table-column prop="focusLevel" label="关注级别" width="110">
          <template #default="s"><el-tag :type="s.row.focusLevel === 'FOCUS' ? 'warning' : 'info'">{{ s.row.focusLevel === 'FOCUS' ? '重点关注' : '普通' }}</el-tag></template>
        </el-table-column>
        <el-table-column label="操作" width="270" fixed="right">
          <template #default="s">
            <el-button link type="primary" @click="openDetail(s.row)">查看</el-button>
            <el-button v-if="!auth.isStudent" link type="primary" @click="goTalk(s.row)">新建谈话</el-button>
            <el-button link @click="summary(s.row)">阶段总结</el-button>
            <el-button link @click="exportHistory(s.row)">导出</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="editVisible" :title="auth.isStudent ? '学生档案详情' : (editing ? '编辑学生档案' : '新增学生')" width="680px">
      <el-form :model="form" label-width="90px" :disabled="auth.isStudent">
        <el-row :gutter="14">
          <el-col :span="12"><el-form-item label="用户名"><el-input v-model="form.username" :disabled="editing" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="初始密码"><el-input v-model="form.password" :disabled="editing" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="姓名"><el-input v-model="form.realName" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="学号"><el-input v-model="form.studentNo" :disabled="editing" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="学院"><el-input v-model="form.college" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="专业"><el-input v-model="form.major" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="班级"><el-input v-model="form.className" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="宿舍"><el-input v-model="form.dormitory" /></el-form-item></el-col>
          <el-col :span="12"><el-form-item label="关注级别"><el-select v-model="form.focusLevel"><el-option label="普通" value="NORMAL" /><el-option label="重点关注" value="FOCUS" /></el-select></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="家庭情况"><el-input v-model="form.familyCondition" type="textarea" /></el-form-item></el-col>
          <el-col :span="24"><el-form-item label="备注"><el-input v-model="form.notes" type="textarea" /></el-form-item></el-col>
        </el-row>
      </el-form>
      <template #footer><el-button @click="editVisible=false">关闭</el-button><el-button v-if="!auth.isStudent" type="primary" @click="save">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="summaryVisible" title="阶段总结" width="680px">
      <div class="text-pre">{{ summaryText }}</div>
    </el-dialog>

    <el-dialog v-model="importVisible" title="Excel 导入学生" width="520px">
      <p class="muted">第一行是表头。列顺序：学号、姓名、学院、专业、班级、电话、宿舍。导入账号默认使用学号，初始密码为 123456。</p>
      <el-button link type="primary" @click="downloadTemplate">下载 Excel 导入模板</el-button>
      <el-upload drag :auto-upload="false" :limit="1" accept=".xlsx,.xls" :on-change="f => importFile = f.raw">
        <div>点击或拖入 Excel 文件</div>
      </el-upload>
      <template #footer><el-button @click="importVisible=false">取消</el-button><el-button type="primary" @click="doImport">开始导入</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import http, { dataOf } from '../api/http'

const auth = useAuthStore(), router = useRouter()
const items = ref([]), editVisible = ref(false), summaryVisible = ref(false), importVisible = ref(false)
const editing = ref(null), summaryText = ref(''), importFile = ref(null)
const filters = reactive({ keyword: '', className: '', focusLevel: '' })
const empty = () => ({ username: '', password: '123456', realName: '', studentNo: '', college: '', major: '', className: '', phone: '', dormitory: '', familyCondition: '', focusLevel: 'NORMAL', notes: '' })
const form = reactive(empty())

async function load() { items.value = dataOf(await http.get('/students', { params: filters })) }
function openCreate() { editing.value = null; Object.assign(form, empty()); editVisible.value = true }
function openDetail(row) { editing.value = row; Object.assign(form, row, { password: '' }); editVisible.value = true }
async function save() {
  if (!form.realName || (!editing.value && (!form.username || !form.studentNo))) return ElMessage.warning('请填写姓名、用户名和学号')
  if (editing.value) await http.put(`/students/${editing.value.userId}`, form)
  else await http.post('/students', form)
  ElMessage.success('保存成功'); editVisible.value = false; load()
}
function goTalk(row) { router.push({ path: '/talks/new', query: { studentId: row.userId } }) }
async function summary(row) { summaryText.value = dataOf(await http.get(`/ai/summary/${row.userId}`)).text; summaryVisible.value = true }
async function exportHistory(row) { await download(`/reports/student/${row.userId}.docx`, `学生谈话历史-${row.studentNo}.docx`) }
async function download(url, name) {
  const res = await http.get(url, { responseType: 'blob' }); const a = document.createElement('a')
  a.href = URL.createObjectURL(res.data); a.download = name; a.click(); URL.revokeObjectURL(a.href)
}
async function downloadTemplate() {
  const res = await http.get('/students/import-template.xlsx', { responseType: 'blob' })
  const a = document.createElement('a'); a.href = URL.createObjectURL(res.data); a.download = '学生导入模板.xlsx'; a.click(); URL.revokeObjectURL(a.href)
}
async function doImport() {
  if (!importFile.value) return ElMessage.warning('请选择 Excel 文件')
  const body = new FormData(); body.append('file', importFile.value)
  const result = dataOf(await http.post('/students/import-excel', body))
  ElMessage.success(`成功 ${result.success} 条，失败 ${result.failed} 条`); importVisible.value = false; load()
}
onMounted(load)
</script>
