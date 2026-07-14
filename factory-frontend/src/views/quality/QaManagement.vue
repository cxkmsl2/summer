<template>
  <div class="page">
    <div class="header-section"><h2>质量检验</h2></div>
    <el-row :gutter="24">
      <el-col :span="12">
        <div class="glass-panel" style="padding:20px">
          <h3 style="margin:0 0 12px;color:#f8fafc">检验记录</h3>
          <el-table :data="inspections" stripe>
            <el-table-column prop="inspectionTypeText" label="类型"/>
            <el-table-column prop="sourceNo" label="来源"/>
            <el-table-column prop="sampleQty" label="抽样数"/>
            <el-table-column prop="defectQty" label="不合格数"/>
            <el-table-column prop="resultText" label="结果"><template #default="{row}"><el-tag :type="row.result===1?'success':'danger'">{{row.resultText}}</el-tag></template></el-table-column>
            <el-table-column prop="inspectorName" label="检验员"/>
          </el-table>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="glass-panel" style="padding:20px">
          <h3 style="margin:0 0 12px;color:#f8fafc">新建检验</h3>
          <el-form :model="qcForm" label-width="100px">
            <el-form-item label="检验类型">
              <el-select v-model="qcForm.inspectionType"><el-option label="IQC (来料检验)" :value="1"/><el-option label="IPQC (过程检验)" :value="2"/><el-option label="OQC (出货检验)" :value="3"/></el-select>
            </el-form-item>
            <el-form-item label="来源工单"><el-input-number v-model="qcForm.sourceId" :min="1"/></el-form-item>
            <el-form-item label="抽样数"><el-input-number v-model="qcForm.sampleQty" :min="1"/></el-form-item>
            <el-form-item label="不合格数"><el-input-number v-model="qcForm.defectQty" :min="0"/></el-form-item>
            <el-form-item label="判定"><el-select v-model="qcForm.result"><el-option label="合格" :value="1"/><el-option label="不合格" :value="2"/></el-select></el-form-item>
            <el-form-item><el-button type="primary" @click="submitQc" :loading="submittingQc">提交检验</el-button></el-form-item>
          </el-form>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getInspections, createInspection } from '../../api/qc'

const inspections = ref([])
const submittingQc = ref(false)
const qcForm = reactive({ inspectionType: 2, sourceId: null, sampleQty: 1, defectQty: 0, result: 1 })

const load = async () => { try { const r = await getInspections({ page: 1, pageSize: 20 }); inspections.value = r.data?.records || [] } catch(e){} }
const submitQc = async () => { submittingQc.value = true; try { await createInspection(qcForm); ElMessage.success('检验已提交'); load() } catch(e){} finally { submittingQc.value = false } }

load()
</script>

<style scoped>
.page { animation: fadeIn 0.5s ease; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to{ opacity: 1; transform: translateY(0); } }
.header-section { margin-bottom: 24px; }
.header-section h2 { margin: 0; font-size: 24px; color: var(--text-primary); }
</style>
