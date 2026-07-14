<template>
  <div class="page">
    <div class="header-section"><h2>仓储管理</h2></div>

    <el-tabs v-model="activeTab" type="border-card" style="background:transparent;border:none">
      <el-tab-pane label="库存查询" name="stock">
        <div class="glass-panel" style="padding:16px;margin-bottom:16px">
          <el-form inline>
            <el-form-item label="批次"><el-input v-model="invQuery.batchNo" clearable @keyup.enter="loadInv"/></el-form-item>
            <el-form-item><el-button type="primary" @click="loadInv">查询</el-button></el-form-item>
          </el-form>
        </div>
        <div class="glass-panel" style="padding:20px">
          <el-table :data="inventory" v-loading="invLoading" stripe>
            <el-table-column prop="materialCode" label="物料编码"/>
            <el-table-column prop="materialName" label="物料名称"/>
            <el-table-column prop="batchNo" label="批次"/>
            <el-table-column prop="quantity" label="库存量"/>
            <el-table-column prop="availableQty" label="可用量"/>
            <el-table-column prop="materialUnit" label="单位"/>
          </el-table>
        </div>
      </el-tab-pane>

      <el-tab-pane label="生产发料" name="issue">
        <div class="glass-panel" style="padding:20px">
          <el-form :model="pickingForm" label-width="100px">
            <el-form-item label="工单ID"><el-input-number v-model="pickingForm.workOrderId" :min="1"/></el-form-item>
            <el-form-item label="物料"><el-select v-model="pickingForm.materialId" filterable><el-option v-for="m in allMats" :key="m.id" :label="m.name" :value="m.id"/></el-select></el-form-item>
            <el-form-item label="批次"><el-input v-model="pickingForm.batchNo"/></el-form-item>
            <el-form-item label="数量"><el-input-number v-model="pickingForm.quantity" :min="0.01"/></el-form-item>
            <el-form-item><el-button type="primary" @click="doIssue" :loading="issuing">发料出库</el-button></el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="成品入库" name="receipt">
        <div class="glass-panel" style="padding:20px">
          <el-form :model="receiptForm" label-width="100px">
            <el-form-item label="工单ID"><el-input-number v-model="receiptForm.workOrderId" :min="1"/></el-form-item>
            <el-form-item label="批次"><el-input v-model="receiptForm.batchNo"/></el-form-item>
            <el-form-item label="数量"><el-input-number v-model="receiptForm.quantity" :min="0.01"/></el-form-item>
            <el-form-item><el-button type="success" @click="doReceipt" :loading="receipting">成品入库</el-button></el-form-item>
          </el-form>
        </div>
      </el-tab-pane>

      <el-tab-pane label="销售出货" name="ship">
        <div class="glass-panel" style="padding:20px">
          <el-form inline><el-form-item label="订单ID"><el-input-number v-model="shipOrderId" :min="1"/></el-form-item><el-form-item><el-button type="warning" @click="doShip">确认出货</el-button></el-form-item></el-form>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getInventory, issueMaterial, receiptGoods, shipOrder } from '../../api/inventory'
import { getAllMaterials } from '../../api/material'

const activeTab = ref('stock')
const inventory = ref([])
const invLoading = ref(false)
const invQuery = reactive({ page:1, pageSize:50, batchNo: '' })

const allMats = ref([])
const issuing = ref(false), receipting = ref(false)
const pickingForm = reactive({ workOrderId: null, materialId: null, batchNo: '', quantity: 1 })
const receiptForm = reactive({ workOrderId: null, batchNo: '', quantity: 1 })
const shipOrderId = ref(null)

const loadInv = async () => { invLoading.value = true; try { const r = await getInventory(invQuery); inventory.value = r.data?.records || [] } catch(e){} finally { invLoading.value = false } }
const doIssue = async () => { issuing.value = true; try { await issueMaterial(pickingForm); ElMessage.success('发料成功'); loadInv() } catch(e){} finally { issuing.value = false } }
const doReceipt = async () => { receipting.value = true; try { await receiptGoods(receiptForm); ElMessage.success('入库成功'); loadInv() } catch(e){} finally { receipting.value = false } }
const doShip = async () => { if(!shipOrderId.value){ElMessage.warning('请输入订单ID');return}; await shipOrder(shipOrderId.value); ElMessage.success('出货成功') }

onMounted(async () => { loadInv(); try { const r = await getAllMaterials(); allMats.value = r.data || [] } catch(e){} })
</script>

<style scoped>
.page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to{ opacity: 1; transform: translateY(0); } }
.header-section { margin-bottom: 24px; }
.header-section h2 { margin: 0; font-size: 24px; color: var(--text-primary); }
:deep(.el-tabs__header) { background: transparent !important; border: none !important; }
:deep(.el-tabs__nav) { background: transparent !important; }
:deep(.el-tabs__item) { color: #94a3b8 !important; }
:deep(.el-tabs__item.is-active) { color: #3b82f6 !important; }
</style>
