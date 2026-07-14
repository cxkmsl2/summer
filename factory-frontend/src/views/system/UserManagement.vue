<template>
  <div class="page">
    <div class="page-header">
      <h2>用户管理</h2>
      <p>管理系统用户与权限</p>
    </div>

    <div class="glass-panel panel-filter">
      <el-form :model="query" inline>
        <el-form-item label="用户名">
          <el-input v-model="query.username" placeholder="搜索用户名" clearable @keyup.enter="load"/>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width: 140px">
            <el-option label="启用" :value="1"/>
            <el-option label="禁用" :value="0"/>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load"><el-icon><Search/></el-icon> 查询</el-button>
          <el-button type="success" @click="openDialog()" v-if="authStore.isAdmin">
            <el-icon><Plus/></el-icon> 新增用户
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="glass-panel panel-table">
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70"/>
        <el-table-column prop="username" label="用户名" width="140"/>
        <el-table-column prop="realName" label="真实姓名" width="140"/>
        <el-table-column prop="roleName" label="角色" width="120"/>
        <el-table-column prop="phone" label="手机" width="160"/>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{row}">
            <el-tag :type="row.status===1?'success':'danger'" effect="light">
              {{row.status===1?'启用':'禁用'}}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间"/>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{row}">
            <el-button size="small" type="primary" link @click="openDialog(row)">编辑</el-button>
            <el-button size="small" :type="row.status===1?'warning':'success'" link @click="toggleStatus(row)">
              {{row.status===1?'禁用':'启用'}}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="query.page"
          :page-size="query.pageSize"
          :total="total"
          layout="total, prev, pager, next"
          @current-change="load"
          background
        />
      </div>
    </div>

    <el-dialog v-model="dialogVisible" :title="isEdit?'编辑用户':'新增用户'" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username"><el-input v-model="form.username"/></el-form-item>
        <el-form-item label="密码" :prop="isEdit?'':'password'"><el-input v-model="form.password" type="password" :placeholder="isEdit?'留空不修改':''"/></el-form-item>
        <el-form-item label="真实姓名" prop="realName"><el-input v-model="form.realName"/></el-form-item>
        <el-form-item label="角色" prop="roleId"><el-select v-model="form.roleId"><el-option v-for="r in roles" :key="r.id" :label="r.roleName" :value="r.id"/></el-select></el-form-item>
        <el-form-item label="手机"><el-input v-model="form.phone"/></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.status" :active-value="1" :inactive-value="0"/></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible=false">取消</el-button><el-button type="primary" @click="submit" :loading="submitting">确定</el-button></template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getUsers, createUser, updateUser, toggleUserStatus } from '../../api/user'
import { getRoles } from '../../api/role'
import { useAuthStore } from '../../store/auth'

const authStore = useAuthStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const query = reactive({ page: 1, pageSize: 10, username: '', status: null })

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const roles = ref([])
const form = reactive({ username: '', password: '', realName: '', roleId: null, phone: '', status: 1 })
const editId = ref(null)

const rules = {
  username: [{ required: true, message: '必填' }],
  realName: [{ required: true, message: '必填' }],
  roleId: [{ required: true, message: '必选' }],
  password: [{ required: true, message: '必填' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getUsers(query)
    tableData.value = res.data.records
    total.value = res.data.total
  } catch(e) { /* */ } finally { loading.value = false }
}

const openDialog = (row) => {
  isEdit.value = !!row
  editId.value = row?.id
  if (row) {
    form.username = row.username
    form.password = ''
    form.realName = row.realName
    form.roleId = roles.value.find(r => r.roleName === row.roleName)?.id || null
    form.phone = row.phone
    form.status = row.status
  } else {
    Object.assign(form, { username: '', password: '', realName: '', roleId: null, phone: '', status: 1 })
  }
  dialogVisible.value = true
}

const submit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) {
      await updateUser(editId.value, form)
    } else {
      await createUser(form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
    dialogVisible.value = false
    load()
  } catch(e) { /* */ } finally { submitting.value = false }
}

const toggleStatus = async (row) => {
  await toggleUserStatus(row.id)
  ElMessage.success('状态已更新')
  load()
}

onMounted(async () => {
  const r = await getRoles()
  roles.value = r.data || []
  load()
})
</script>

<style scoped>
.page { animation: fadeIn 0.4s ease; }
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-header {
  margin-bottom: 20px;
}
.page-header h2 {
  margin: 0 0 4px 0;
  font-size: 26px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 0.5px;
}
.page-header p {
  margin: 0;
  color: var(--text-secondary);
  font-size: 13px;
}

.panel-filter {
  padding: 20px 24px;
  margin-bottom: 16px;
}

.panel-table {
  padding: 20px 24px;
}

.pagination-wrap {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>