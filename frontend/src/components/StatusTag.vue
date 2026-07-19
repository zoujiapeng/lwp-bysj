<template><el-tag :type="type" size="small">{{ label }}</el-tag></template>
<script setup>
import { computed } from 'vue'
const props = defineProps({ value: String })
const labels = {
  PENDING: '待处理', ACCEPTED: '已接受', REJECTED: '已拒绝', COMPLETED: '已完成', CANCELLED: '已取消',
  DRAFT: '草稿', ARCHIVED: '已归档', NORMAL: '普通', URGENT: '紧急', SENSITIVE: '敏感'
}
const label = computed(() => labels[props.value] || props.value || '-')
const type = computed(() => ({ COMPLETED: 'success', ACCEPTED: 'success', REJECTED: 'danger', CANCELLED: 'info', URGENT: 'danger', PENDING: 'warning', ARCHIVED: 'success', SENSITIVE: 'danger' }[props.value] || 'info'))
</script>
