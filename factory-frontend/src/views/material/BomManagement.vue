<template>
  <div class="page">
    <div class="header-section"><h2>BOM 管理</h2></div>
    <el-row :gutter="24">
      <el-col :span="8">
        <div class="glass-panel" style="padding:16px">
          <div style="display:flex;justify-content:space-between;margin-bottom:12px">
            <span style="font-weight:600;color:#f8fafc">BOM列表</span>
            <el-button type="primary" size="small" @click="openCreateDialog">新建BOM</el-button>
          </div>
          <div v-for="b in bomList" :key="b.id" class="bom-item" :class="{active:selectedBom?.id===b.id}" @click="selectBom(b)">
            <div style="font-weight:500">{{ b.parentMaterialName }}</div>
            <div style="font-size:12px;color:#94a3b8">版本: {{ b.version }} | {{ b.items?.length || 0 }}项子物料</div>
          </div>
          <el-empty v-if="bomList.length===0" description="暂无BOM数据"/>
        </div>
      </el-col>
      <el-col :span="16">
        <div class="glass-panel" style="padding:16px">
          <div v-if="selectedBom">
            <h3 style="color:#f8fafc;margin:0 0 12px">{{ selectedBom.parentMaterialName }} — BOM明细 (版本: {{selectedBom.version}})</h3>
            <el-table :data="selectedBom.items" stripe>
              <el-table-column prop="childMaterialCode" label="物料编码"/>
              <el-table-column prop="childMaterialName" label="物料名称"/>
              <el-table-column prop="childMaterialUnit" label="单位"/>
              <el-table-column prop="quantity" label="用量"/>
              <el-table-column prop="position" label="位号"/>
            </el-table>
            <el-button type="danger" size="small" style="margin-top:12px" @click="deleteBom(selectedBom.id)">删除此BOM</el-button>
          </div>
          <el-empty v-else description="请选择一个BOM查看详情"/>
        </div>
      </el-col>
    </el-row>

    <el-dialog v-model="dialogVisible" title="新建BOM" width="500px">
      <el-form :model="bomForm" ref="bomFormRef" label-width="100px">
        <el-form-item label="成品物料" prop="parentMaterialId">
          <el-select v-model="bomForm.parentMaterialId" filterable placeholder="选择成品">
            <el-option v-for="m in finishedMaterials" :key="m.id" :label="m.name + ' (' + m.materialCode + ')'" :value="m.id"/>
          </el-select>
        </el-form-item>
        <el-form-item label="版本号"><el-input v-model="bomForm.version" placeholder="如 V1.0"/></el-form-item>
        <el-divider>BOM明细</el-divider>
        <div v-for="(item,idx) in bomForm.items" :key="idx" style="display:flex;gap:8px;margin-bottom:8px">
          <el-select v-model="item.childMaterialId" placeholder="物料" filterable style="flex:2">
            <el-option v-for="m in allMaterials" :key="m.id" :label="m.name" :value="m.id"/>
          </el-select>
          <el-input-number v-model="item.quantity" :min="0.01" :step="1" style="flex:1"/>
          <el-input v-model="item.position" placeholder="位号" style="flex:1"/>
          <el-button icon="Delete" circle @click="bomForm.items.splice(idx,1)"/>
        </div>
        <el-button type="primary" size="small" @click="bomForm.items.push({childMaterialId:null,quantity:1,position:''})">+ 添加物料</el-button>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="createBom">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBoms, getBomDetail, createBom as apiCreateBom, deleteBom as apiDeleteBom } from '../../api/bom'
import { getAllMaterials } from '../../api/material'

const bomList = ref([])
const selectedBom = ref(null)
const dialogVisible = ref(false)
const bomFormRef = ref(null)
const bomForm = reactive({ parentMaterialId: null, version: 'V1.0', items: [{childMaterialId:null,quantity:1,position:''}] })
const finishedMaterials = ref([])
const allMaterials = ref([])

const loadBoms = async () => {
  try { const r = await getBoms(); bomList.value = r.data || [] } catch(e){}
}
const selectBom = async (b) => {
  try { const r = await getBomDetail(b.id); selectedBom.value = r.data } catch(e){}
}
const openCreateDialog = () => { dialogVisible.value = true }
const createBom = async () => {
  if (!bomForm.parentMaterialId) { ElMessage.warning('请选择成品'); return }
  await apiCreateBom(bomForm)
  ElMessage.success('创建成功')
  dialogVisible.value = false
  loadBoms()
}
const deleteBom = async (id) => {
  await ElMessageBox.confirm('确定删除?','提示',{type:'warning'})
  await apiDeleteBom(id)
  ElMessage.success('已删除')
  selectedBom.value = null
  loadBoms()
}

onMounted(async () => {
  loadBoms()
  try { const r = await getAllMaterials(); allMaterials.value = r.data || []; finishedMaterials.value = allMaterials.value.filter(m=>m.category===1) } catch(e){}
})
</script>

<style scoped>
.page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to{ opacity: 1; transform: translateY(0); } }
.header-section { margin-bottom: 24px; }
.header-section h2 { margin: 0; font-size: 24px; color: var(--text-primary); }
.bom-item { padding: 10px 12px; cursor: pointer; border-radius: 8px; margin-bottom: 4px; transition: background 0.2s; }
.bom-item:hover { background: rgba(59,130,246,0.1); }
.bom-item.active { background: rgba(59,130,246,0.2); border-left: 3px solid #3b82f6; }
</style>
