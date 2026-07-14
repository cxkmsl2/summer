<template>
  <div class="page">
    <div class="header-section"><h2>生产工单管理</h2></div>
    <div class="glass-panel" style="padding:20px;margin-bottom:16px">
      <el-form :model="query" inline>
        <el-form-item label="工单号"><el-input v-model="query.woNo" clearable/></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" clearable><el-option label="已计划" :value="1"/><el-option label="已下达" :value="2"/><el-option label="生产中" :value="3"/><el-option label="已完工" :value="4"/><el-option label="已关闭" :value="5"/></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="load">查询</el-button><el-button type="success" @click="openCreateDialog">新建工单</el-button></el-form-item>
      </el-form>
    </div>

    <div class="glass-panel" style="padding:20px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="woNo" label="工单号"/>
        <el-table-column prop="materialName" label="产品"/>
        <el-table-column prop="quantity" label="计划数量"/>
        <el-table-column prop="completedQty" label="已完成"/>
        <el-table-column label="进度"><template #default="{row}"><el-progress :percentage="row.quantity?Math.round(row.completedQty/row.quantity*100):0"/></template></el-table-column>
        <el-table-column prop="statusText" label="状态"><template #default="{row}"><el-tag :type="statusType(row.status)">{{row.statusText}}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{row}">
            <el-button size="small" type="primary" v-if="row.status===1" @click="release(row)">下达</el-button>
            <el-button size="small" type="success" v-if="row.status===4" @click="closeWo(row.id)">关闭</el-button>
            <el-button size="small" @click="showDetail(row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.page" :page-size="query.pageSize" :total="total" layout="total,prev,pager,next" @current-change="load" style="margin-top:16px"/>
    </div>

    <el-dialog v-model="detailVisible" title="工单详情" width="600px">
      <div v-if="detail">
        <p>工单号: {{ detail.woNo }}</p><p>产品: {{ detail.materialName }}</p><p>计划数量: {{ detail.quantity }}</p><p>状态: {{ detail.statusText }}</p>
        <el-divider>工序列表</el-divider>
        <el-table :data="detail.steps" stripe size="small">
          <el-table-column prop="stepSeq" label="序号" width="60"/>
          <el-table-column prop="stepName" label="工序"/>
          <el-table-column prop="workCenter" label="工作中心"/>
          <el-table-column prop="statusText" label="状态"/>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog v-model="createVisible" title="新建工单" width="450px">
      <el-form :model="woForm" label-width="100px">
        <el-form-item label="产品"><el-select v-model="woForm.materialId" filterable><el-option v-for="m in finishedMaterials" :key="m.id" :label="m.name" :value="m.id"/></el-select></el-form-item>
        <el-form-item label="数量"><el-input-number v-model="woForm.quantity" :min="1"/></el-form-item>
        <el-form-item label="关联订单"><el-input v-model="woForm.salesOrderId" placeholder="可选"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="createVisible=false">取消</el-button><el-button type="primary" @click="create">确定</el-button></template>
    </el-dialog>

    <el-dialog v-model="releaseVisible" title="下达工单" width="400px">
      <el-form label-width="100px">
        <el-form-item label="计划开始"><el-date-picker v-model="releaseForm.planStartTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss"/></el-form-item>
        <el-form-item label="计划结束"><el-date-picker v-model="releaseForm.planEndTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="releaseVisible=false">取消</el-button><el-button type="primary" @click="doRelease">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getWorkOrders, getWorkOrderDetail, createWorkOrder, releaseWorkOrder, closeWorkOrder } from '../../api/workOrder'
import { getAllMaterials } from '../../api/material'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ page: 1, pageSize: 10, woNo: '', status: null })

const detailVisible = ref(false), detail = ref(null)
const createVisible = ref(false), woForm = reactive({ materialId: null, quantity: 1, salesOrderId: null })
const releaseVisible = ref(false), releaseId = ref(null)
const releaseForm = reactive({ planStartTime: '', planEndTime: '' })
const finishedMaterials = ref([])

const statusType = (s) => ({1:'warning',2:'info',3:'',4:'success',5:'danger'}[s]||'')

const load = async () => { loading.value = true; try { const r = await getWorkOrders(query); tableData.value = r.data.records; total.value = r.data.total } catch(e){} finally { loading.value = false } }
const showDetail = async (row) => { try { const r = await getWorkOrderDetail(row.id); detail.value = r.data; detailVisible.value = true } catch(e){} }
const openCreateDialog = async () => { try { const r = await getAllMaterials(); finishedMaterials.value = (r.data||[]).filter(m=>m.category===1) } catch(e){}; createVisible.value = true }
const create = async () => { if(!woForm.materialId){ElMessage.warning('请选择产品');return}; await createWorkOrder(woForm); ElMessage.success('创建成功'); createVisible.value = false; load() }
const release = (row) => { releaseId.value = row.id; releaseVisible.value = true }
const doRelease = async () => { 
  try {
    await releaseWorkOrder(releaseId.value, releaseForm); 
    ElMessage.success('已下达'); 
    releaseVisible.value = false; 
    load();
  } catch(e) {
    // Error is handled by request interceptor, but we still catch it here to prevent breaking the flow
    console.error('Release failed', e);
  }
}
const closeWo = async (id) => { await closeWorkOrder(id); ElMessage.success('已关闭'); load() }

load()
</script>

<style scoped>
.page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to{ opacity: 1; transform: translateY(0); } }
.header-section { margin-bottom: 24px; }
.header-section h2 { margin: 0; font-size: 24px; color: var(--text-primary); }
</style>
