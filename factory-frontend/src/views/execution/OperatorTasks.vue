<template>
  <div class="page">
    <div class="header-section"><h2>我的任务（车间操作）</h2></div>

    <!-- Scan Gun Input -->
    <div class="glass-panel scan-panel">
      <el-input ref="scanInput" v-model="scanCode" placeholder="扫描/输入工单号或条码，回车确认..." size="large" @keyup.enter="handleScan" clearable>
        <template #prefix><el-icon><Search/></el-icon></template>
      </el-input>
    </div>

    <!-- Current Task Card -->
    <div v-if="currentStep" class="glass-panel task-card">
      <div class="task-header">
        <h3>{{ currentStep.stepName }}</h3>
        <el-tag :type="currentStep.status===2?'':'info'">{{ currentStep.statusText }}</el-tag>
      </div>
      <div class="task-info">
        <span>工单: {{ currentStep.workOrderId }}</span>
        <span>工作中心: {{ currentStep.workCenter }}</span>
        <span>计划工时: {{ currentStep.planHours }} 分钟</span>
      </div>
      <div class="task-actions">
        <el-button type="primary" size="large" @click="startWork" v-if="currentStep.status===1" :loading="starting">
          <el-icon><VideoPlay/></el-icon> 开工
        </el-button>
        <el-button type="success" size="large" @click="showReport=true" v-if="currentStep.status===2">
          <el-icon><Check/></el-icon> 报工
        </el-button>
      </div>
    </div>

    <!-- Work Report Form -->
    <div v-if="showReport" class="glass-panel report-form" style="padding:20px;margin-top:16px">
      <h3>报工 — {{ currentStep?.stepName }}</h3>
      <el-form :model="reportForm" label-width="100px">
        <el-form-item label="良品数量"><el-input-number v-model="reportForm.goodQty" :min="0" size="large"/></el-form-item>
        <el-form-item label="不良品数量"><el-input-number v-model="reportForm.defectQty" :min="0" size="large"/></el-form-item>
        <el-form-item label="不良记录" v-if="reportForm.defectQty>0">
          <div v-for="(d,i) in reportForm.defects" :key="i" style="display:flex;gap:8px;margin-bottom:4px">
            <el-input v-model="d.defectCode" placeholder="不良代码" style="flex:1"/>
            <el-input-number v-model="d.quantity" :min="1" style="width:100px"/>
            <el-button icon="Delete" circle @click="reportForm.defects.splice(i,1)"/>
          </div>
          <el-button size="small" @click="reportForm.defects.push({defectCode:'',quantity:1})">+ 添加</el-button>
        </el-form-item>
        <el-form-item label="备注"><el-input v-model="reportForm.remark" type="textarea"/></el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitReport" :loading="reporting">提交报工</el-button>
          <el-button @click="showReport=false">取消</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- Task List -->
    <div class="glass-panel" style="padding:20px;margin-top:16px">
      <h3 style="color:#f8fafc;margin:0 0 12px">待生产任务</h3>
      <el-table :data="tasks" stripe>
        <el-table-column prop="workOrderId" label="工单ID"/>
        <el-table-column prop="stepName" label="工序"/>
        <el-table-column prop="workCenter" label="工作中心"/>
        <el-table-column prop="statusText" label="状态"/>
        <el-table-column label="操作"><template #default="{row}"><el-button size="small" @click="selectTask(row)">选择</el-button></template></el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { startWork as apiStart, reportWork as apiReport, getOperatorTasks } from '../../api/workReport'

const scanInput = ref(null)
const scanCode = ref('')
const tasks = ref([])
const currentStep = ref(null)
const starting = ref(false)
const showReport = ref(false)
const reporting = ref(false)
const reportForm = reactive({ workOrderStepId: null, reportType: 2, goodQty: 0, defectQty: 0, remark: '', defects: [] })

const loadTasks = async () => { try { const r = await getOperatorTasks(); tasks.value = r.data || [] } catch(e){} }

const handleScan = async () => {
  const code = scanCode.value.trim()
  if (!code) return
  // Try to find the step by work order number
  const matched = tasks.value.find(t => t.workOrderId == code || t.id == code)
  if (matched) {
    currentStep.value = matched
    reportForm.workOrderStepId = matched.id
    reportForm.goodQty = 0; reportForm.defectQty = 0; reportForm.remark = ''; reportForm.defects = []
    showReport.value = false
    ElMessage.success(`已选择: ${matched.stepName}`)
  } else {
    ElMessage.warning('未找到匹配任务')
  }
  scanCode.value = ''
}

const selectTask = (row) => { currentStep.value = row; reportForm.workOrderStepId = row.id; reportForm.goodQty = 0; reportForm.defectQty = 0; reportForm.remark = ''; reportForm.defects = []; showReport.value = false }

const startWork = async () => {
  starting.value = true
  try { await apiStart({ workOrderStepId: currentStep.value.id, reportType: 1 }); ElMessage.success('已开工'); currentStep.value.status = 2; currentStep.value.statusText = '生产中'; loadTasks() }
  catch(e){} finally { starting.value = false }
}

const submitReport = async () => {
  reporting.value = true
  try {
    await apiReport({ ...reportForm, workOrderStepId: currentStep.value.id, defects: reportForm.defectQty>0?reportForm.defects:null })
    ElMessage.success('报工成功')
    showReport.value = false
    currentStep.value = null
    loadTasks()
  } catch(e){} finally { reporting.value = false }
}

onMounted(() => { loadTasks() })
</script>

<style scoped>
.page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to{ opacity: 1; transform: translateY(0); } }
.header-section { margin-bottom: 24px; }
.header-section h2 { margin: 0; font-size: 24px; color: var(--text-primary); }
.scan-panel { padding: 20px; margin-bottom: 16px; }
.task-card { padding: 24px; }
.task-header { display: flex; align-items: center; gap: 16px; margin-bottom: 12px; }
.task-header h3 { margin: 0; color: #f8fafc; }
.task-info { display: flex; gap: 24px; color: #94a3b8; margin-bottom: 16px; }
.task-actions { display: flex; gap: 12px; }
</style>
