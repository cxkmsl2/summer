<template>
  <div class="page">
    <div class="header-section"><h2>工艺路线管理</h2></div>
    <div class="glass-panel" style="padding:16px;margin-bottom:16px">
      <el-button type="primary" @click="openCreateDialog">新增路线</el-button>
    </div>
    <div class="glass-panel" style="padding:20px">
      <el-table :data="routings" stripe>
        <el-table-column prop="materialName" label="产品"/>
        <el-table-column prop="name" label="路线名称"/>
        <el-table-column label="工序步骤"><template #default="{row}">{{ row.steps?.map(s=>s.stepName).join(' → ') }}</template></el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{row}"><el-button size="small" @click="showDetail(row)">查看</el-button><el-button size="small" type="danger" @click="del(row.id)">删除</el-button></template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="createVisible" title="新增工艺路线" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="产品"><el-select v-model="form.materialId" filterable><el-option v-for="m in finishedMaterials" :key="m.id" :label="m.name" :value="m.id"/></el-select></el-form-item>
        <el-form-item label="路线名称"><el-input v-model="form.name"/></el-form-item>
        <el-divider>工序步骤</el-divider>
        <div v-for="(s,idx) in form.steps" :key="idx" style="display:flex;gap:6px;margin-bottom:8px">
          <el-input-number v-model="s.stepSeq" :min="1" style="width:60px"/>
          <el-input v-model="s.stepName" placeholder="工序名" style="flex:1"/>
          <el-input v-model="s.workCenter" placeholder="工作中心" style="flex:1"/>
          <el-input-number v-model="s.defaultManHours" :min="0" :precision="1" style="width:80px"/>
          <el-button icon="Delete" circle @click="form.steps.splice(idx,1)"/>
        </div>
        <el-button type="primary" size="small" @click="form.steps.push({stepSeq:form.steps.length+1,stepName:'',workCenter:'',defaultManHours:0})">+ 添加工序</el-button>
      </el-form>
      <template #footer><el-button @click="createVisible=false">取消</el-button><el-button type="primary" @click="create">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoutings, createRouting, deleteRouting } from '../../api/routing'
import { getAllMaterials } from '../../api/material'

const routings = ref([])
const createVisible = ref(false)
const finishedMaterials = ref([])
const form = reactive({ materialId: null, name: '', steps: [{ stepSeq: 1, stepName: '', workCenter: '', defaultManHours: 0 }] })

const load = async () => { try { const r = await getRoutings(); routings.value = r.data||[] } catch(e){} }
const openCreateDialog = async () => { try { const r = await getAllMaterials(); finishedMaterials.value = (r.data||[]).filter(m=>m.category===1) } catch(e){}; createVisible.value = true }
const showDetail = (row) => {} // detail is already in table
const create = async () => { await createRouting(form); ElMessage.success('创建成功'); createVisible.value = false; load() }
const del = async (id) => { await ElMessageBox.confirm('确定删除?','提示',{type:'warning'}); await deleteRouting(id); ElMessage.success('已删除'); load() }
load()
</script>

<style scoped>
.page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to{ opacity: 1; transform: translateY(0); } }
.header-section { margin-bottom: 24px; }
.header-section h2 { margin: 0; font-size: 24px; color: var(--text-primary); }
</style>
