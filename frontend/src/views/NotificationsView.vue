<template>
  <div class="page">
    <div class="page-header"><h1 class="page-title">通知</h1><el-button @click="readAll">全部已读</el-button></div>
    <div class="panel">
      <el-empty v-if="!items.length" description="暂无通知" />
      <div v-for="item in items" :key="item.id" class="notice" :class="{unread:!item.readFlag}" @click="read(item)">
        <div><strong>{{item.title}}</strong><span class="time">{{item.createdAt}}</span></div>
        <div class="content">{{item.content}}</div>
      </div>
    </div>
  </div>
</template>
<script setup>
import { onMounted, ref } from 'vue'
import http,{dataOf} from '../api/http'
const items=ref([])
async function load(){items.value=dataOf(await http.get('/notifications'))}
async function read(item){if(!item.readFlag){await http.put(`/notifications/${item.id}/read`);item.readFlag=true}}
async function readAll(){await http.put('/notifications/read-all');load()}
onMounted(load)
</script>
<style scoped>.notice{padding:14px 8px;border-bottom:1px solid #eee;cursor:pointer}.notice.unread{background:#f0f7ff}.time{float:right;color:#909399;font-size:12px}.content{margin-top:8px;color:#606266;line-height:1.6}</style>
