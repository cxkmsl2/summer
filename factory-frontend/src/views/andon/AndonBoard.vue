<template>
  <div class="page">
    <div class="header-section"><h2>异常呼叫看板 (Andon)</h2></div>

    <div class="glass-panel" style="padding:16px;margin-bottom:16px">
      <el-button type="danger" @click="triggerVisible=true">发起异常呼叫</el-button>
      <el-button @click="load" style="margin-left:8px">刷新</el-button>
    </div>

    <el-row :gutter="16">
      <el-col :span="8" v-for="call in calls" :key="call.id">
        <div class="glass-panel andon-card" :class="'status-'+call.status">
          <div class="andon-header">
            <el-tag :type="andonStatusType(call.status)">{{ call.statusText }}</el-tag>
            <span style="color:#94a3b8;font-size:12px">{{ call.createTime }}</span>
          </div>
          <div class="andon-body">
            <h4>{{ call.callType }}</h4>
            <p>{{ call.description || '无描述' }}</p>
            <div style="color:#94a3b8;font-size:13px">工作中心: {{ call.workCenter }} | 呼叫者: {{ call.callerName }}</div>
          </div>
          <div class="andon-actions">
            <el-button size="small" type="primary" v-if="call.status===1" @click="handle(call.id)">接单处理</el-button>
            <el-button size="small" type="success" v-if="call.status===2" @click="resolve(call.id)">标记解决</el-button>
          </div>
        </div>
      </el-col>
    </el-row>
    <el-empty v-if="calls.length===0" description="暂无活跃异常"/>

    <el-dialog v-model="triggerVisible" title="发起异常呼叫" width="400px">
      <el-form :model="andonForm" label-width="100px">
        <el-form-item label="工作中心"><el-input v-model="andonForm.workCenter"/></el-form-item>
        <el-form-item label="异常类型"><el-select v-model="andonForm.callType"><el-option label="缺料" value="缺料"/><el-option label="设备故障" value="设备故障"/><el-option label="质量问题" value="质量问题"/><el-option label="其他" value="其他"/></el-select></el-form-item>
        <el-form-item label="描述"><el-input v-model="andonForm.description" type="textarea"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="triggerVisible=false">取消</el-button><el-button type="danger" @click="trigger">发起呼叫</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getActiveAndon, triggerAndon, handleAndon, resolveAndon } from '../../api/andon'

const calls = ref([])
const triggerVisible = ref(false)
const andonForm = reactive({ workCenter: '', callType: '缺料', description: '' })
let timer = null

const andonStatusType = (s) => ({1:'danger',2:'warning',3:'success'}[s]||'')

const load = async () => { try { const r = await getActiveAndon(); calls.value = r.data || [] } catch(e){} }
const trigger = async () => { await triggerAndon(andonForm); ElMessage.success('异常已呼叫'); triggerVisible.value = false; load() }
const handle = async (id) => { await handleAndon(id); ElMessage.success('已接单'); load() }
const resolve = async (id) => { await resolveAndon(id, {}); ElMessage.success('已解决'); load() }

onMounted(() => { load(); timer = setInterval(load, 15000) })
onUnmounted(() => { if (timer) clearInterval(timer) })
</script>

<style scoped>
.page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to{ opacity: 1; transform: translateY(0); } }
.header-section { margin-bottom: 24px; }
.header-section h2 { margin: 0; font-size: 24px; color: var(--text-primary); }
.andon-card { padding: 20px; min-height: 180px; transition: transform 0.2s; }
.andon-card:hover { transform: translateY(-4px); }
.andon-card.status-1 { border-left: 4px solid #ef4444; }
.andon-card.status-2 { border-left: 4px solid #f59e0b; }
.andon-card.status-3 { border-left: 4px solid #10b981; }
.andon-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.andon-body h4 { margin: 0 0 8px 0; color: #f8fafc; }
.andon-body p { color: #94a3b8; margin: 0 0 8px 0; }
.andon-actions { margin-top: 12px; }
</style>
