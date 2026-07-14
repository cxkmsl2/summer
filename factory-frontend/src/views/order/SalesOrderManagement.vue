<template>
  <div class="page">
    <div class="header-section"><h2>销售订单管理</h2></div>
    <div class="glass-panel" style="padding:20px;margin-bottom:16px">
      <el-form :model="query" inline>
        <el-form-item label="订单号"><el-input v-model="query.orderNo" clearable @keyup.enter="load"/></el-form-item>
        <el-form-item label="客户"><el-input v-model="query.customerName" clearable/></el-form-item>
        <el-form-item label="状态"><el-select v-model="query.status" clearable><el-option label="待审核" :value="1"/><el-option label="已审核" :value="2"/><el-option label="生产中" :value="3"/><el-option label="已出货" :value="4"/><el-option label="已取消" :value="5"/></el-select></el-form-item>
        <el-form-item><el-button type="primary" @click="load">查询</el-button><el-button type="success" @click="openCreateDialog">新建订单</el-button></el-form-item>
      </el-form>
    </div>

    <div class="glass-panel" style="padding:20px">
      <el-table :data="tableData" v-loading="loading" stripe @expand="onExpand">
        <el-table-column type="expand">
          <template #default="{row}">
            <el-table :data="row._items" size="small" stripe><el-table-column prop="materialName" label="物料"/><el-table-column prop="quantity" label="数量"/><el-table-column prop="price" label="单价"/></el-table>
          </template>
        </el-table-column>
        <el-table-column prop="orderNo" label="订单号"/>
        <el-table-column prop="customerName" label="客户"/>
        <el-table-column prop="orderDate" label="下单日期"/>
        <el-table-column prop="deliveryDate" label="交付日期"/>
        <el-table-column prop="statusText" label="状态"><template #default="{row}"><el-tag :type="statusType(row.status)">{{row.statusText}}</el-tag></template></el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{row}">
            <el-button size="small" type="success" v-if="row.status===1" @click="approve(row.id)">审核</el-button>
            <el-button size="small" type="danger" v-if="row.status!==4&&row.status!==5" @click="cancel(row.id)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination v-model:current-page="query.page" :page-size="query.pageSize" :total="total" layout="total,prev,pager,next" @current-change="load" style="margin-top:16px"/>
    </div>

    <el-dialog v-model="dialogVisible" title="新建订单" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="客户名称"><el-input v-model="form.customerName"/></el-form-item>
        <el-form-item label="交付日期"><el-date-picker v-model="form.deliveryDate" type="date" value-format="YYYY-MM-DD"/></el-form-item>
        <el-divider>订单明细</el-divider>
        <div v-for="(item,idx) in form.items" :key="idx" style="display:flex;gap:8px;margin-bottom:8px">
          <el-select v-model="item.materialId" placeholder="成品物料" filterable style="flex:2"><el-option v-for="m in finishedMaterials" :key="m.id" :label="m.name" :value="m.id"/></el-select>
          <el-input-number v-model="item.quantity" :min="1" style="flex:1"/>
          <el-input-number v-model="item.price" :min="0" :precision="2" style="flex:1"/>
          <el-button icon="Delete" circle @click="form.items.splice(idx,1)"/>
        </div>
        <el-button type="primary" size="small" @click="form.items.push({materialId:null,quantity:1,price:0})">+ 添加</el-button>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="create">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getOrders, getOrderDetail, createOrder, approveOrder, cancelOrder } from '../../api/order'
import { getAllMaterials } from '../../api/material'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ page: 1, pageSize: 10, orderNo: '', customerName: '', status: null })
const dialogVisible = ref(false)
const finishedMaterials = ref([])
const form = reactive({ customerName: '', deliveryDate: '', items: [{ materialId: null, quantity: 1, price: 0 }] })

const statusType = (s) => ({1:'warning',2:'info',3:'',4:'success',5:'danger'}[s]||'')

const load = async () => {
  loading.value = true
  try { const r=await getOrders(query); tableData.value = r.data.records; total.value = r.data.total } catch(e){} finally { loading.value = false }
}
const onExpand = async (row, rows) => {
  try { const r = await getOrderDetail(row.id); row._items = r.data?.items || [] } catch(e){}
}
const openCreateDialog = async () => {
  try { const r = await getAllMaterials(); finishedMaterials.value = (r.data||[]).filter(m=>m.category===1) } catch(e){}
  dialogVisible.value = true
}
const create = async () => {
  if (!form.customerName || !form.deliveryDate) { ElMessage.warning('请填写完整信息'); return }
  await createOrder(form)
  ElMessage.success('创建成功')
  dialogVisible.value = false
  load()
}
const approve = async (id) => { await approveOrder(id); ElMessage.success('已审核'); load() }
const cancel = async (id) => { await cancelOrder(id); ElMessage.success('已取消'); load() }

load()
</script>

<style scoped>
.page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to{ opacity: 1; transform: translateY(0); } }
.header-section { margin-bottom: 24px; }
.header-section h2 { margin: 0; font-size: 24px; color: var(--text-primary); }
</style>
