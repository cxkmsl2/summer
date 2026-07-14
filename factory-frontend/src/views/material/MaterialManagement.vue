<template>
  <div class="page">
    <div class="header-section"><h2>物料管理</h2></div>
    <div class="glass-panel" style="padding:20px;margin-bottom:16px">
      <el-form :model="query" inline>
        <el-form-item label="编码"><el-input v-model="query.materialCode" clearable @keyup.enter="load"/></el-form-item>
        <el-form-item label="名称"><el-input v-model="query.name" clearable @keyup.enter="load"/></el-form-item>
        <el-form-item label="类别"><el-select v-model="query.category" clearable><el-option label="成品" :value="1"/><el-option label="半成品" :value="2"/><el-option label="原材料" :value="3"/></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="load">查询</el-button><el-button type="success" @click="openDialog()">新增</el-button></el-form-item>
      </el-form>
    </div>

    <div class="glass-panel" style="padding:20px">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="materialCode" label="物料编码"/>
        <el-table-column prop="name" label="名称"/>
        <el-table-column prop="category" label="类别"><template #default="{row}"><el-tag>{{ ['','成品','半成品','原材料'][row.category] }}</el-tag></template></el-table-column>
        <el-table-column prop="unit" label="单位"/>
        <el-table-column prop="spec" label="规格"/>
        <el-table-column prop="enableSerial" label="序列号"><template #default="{row}">{{ row.enableSerial===1?'是':'否' }}</template></el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{row}"><el-button size="small" @click="openDialog(row)">编辑</el-button><el-button size="small" type="danger" @click="del(row.id)">删除</el-button></template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.page" :page-size="query.pageSize" :total="total" layout="total,prev,pager,next" @current-change="load" style="margin-top:16px"/>
    </div>

    <el-dialog v-model="dialogVisible" title="物料信息" width="500px">
      <el-form :model="form" ref="formRef" label-width="100px">
        <el-form-item label="物料编码"><el-input v-model="form.materialCode"/></el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name"/></el-form-item>
        <el-form-item label="类别"><el-select v-model="form.category"><el-option label="成品" :value="1"/><el-option label="半成品" :value="2"/><el-option label="原材料" :value="3"/></el-select></el-form-item>
        <el-form-item label="单位"><el-input v-model="form.unit"/></el-form-item>
        <el-form-item label="规格"><el-input v-model="form.spec"/></el-form-item>
        <el-form-item label="序列号管理"><el-switch v-model="form.enableSerial" :active-value="1" :inactive-value="0"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="submit">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMaterials, createMaterial, updateMaterial, deleteMaterial } from '../../api/material'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ page: 1, pageSize: 10, materialCode: '', name: '', category: null })

const dialogVisible = ref(false)
const formRef = ref(null)
const editId = ref(null)
const form = reactive({ materialCode: '', name: '', category: 1, unit: 'PCS', spec: '', enableSerial: 0 })

const load = async () => {
  loading.value = true
  try { const res = await getMaterials(query); tableData.value = res.data.records; total.value = res.data.total } catch(e){} finally { loading.value = false }
}
load()

const openDialog = (row) => {
  editId.value = row?.id
  if (row) Object.assign(form, row)
  else Object.assign(form, { materialCode: '', name: '', category: 1, unit: 'PCS', spec: '', enableSerial: 0 })
  dialogVisible.value = true
}

const submit = async () => {
  if (editId.value) await updateMaterial(editId.value, form)
  else await createMaterial(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

const del = async (id) => {
  await ElMessageBox.confirm('确定删除?', '提示', { type: 'warning' })
  await deleteMaterial(id)
  ElMessage.success('删除成功')
  load()
}
</script>

<style scoped>
.page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to{ opacity: 1; transform: translateY(0); } }
.header-section { margin-bottom: 24px; }
.header-section h2 { margin: 0; font-size: 24px; color: var(--text-primary); }
</style>
