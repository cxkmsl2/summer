<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '240px'" class="aside glass-panel-dark">
      <div class="logo">
        <el-icon class="logo-icon" size="24"><Setting /></el-icon>
        <h3 v-show="!isCollapse">玩具汽车工厂</h3>
      </div>

      <el-menu
        default-active="/dashboard"
        class="el-menu-vertical"
        :collapse="isCollapse"
        background-color="transparent"
        text-color="#94a3b8"
        active-text-color="#ffffff"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataLine /></el-icon>
          <template #title><span>工作台</span></template>
        </el-menu-item>

        <!-- System Management (admin only) -->
        <el-menu-item index="/users" v-if="authStore.isAdmin">
          <el-icon><UserFilled /></el-icon>
          <template #title><span>用户管理</span></template>
        </el-menu-item>

        <!-- Materials & BOM -->
        <el-menu-item index="/materials" v-if="authStore.hasRole(['admin', 'planner'])">
          <el-icon><Box /></el-icon>
          <template #title><span>物料管理</span></template>
        </el-menu-item>
        <el-menu-item index="/boms" v-if="authStore.hasRole(['admin', 'planner'])">
          <el-icon><Connection /></el-icon>
          <template #title><span>BOM管理</span></template>
        </el-menu-item>

        <!-- Orders -->
        <el-menu-item index="/orders" v-if="authStore.hasRole(['admin', 'planner'])">
          <el-icon><Document /></el-icon>
          <template #title><span>销售订单</span></template>
        </el-menu-item>

        <!-- Planning -->
        <el-menu-item index="/routings" v-if="authStore.hasRole(['admin', 'planner'])">
          <el-icon><Guide /></el-icon>
          <template #title><span>工艺路线</span></template>
        </el-menu-item>
        <el-menu-item index="/work-orders" v-if="authStore.hasRole(['admin', 'planner', 'manager'])">
          <el-icon><List /></el-icon>
          <template #title><span>生产工单</span></template>
        </el-menu-item>

        <!-- Operator -->
        <el-menu-item index="/operator-tasks" v-if="authStore.role === 'operator'">
          <el-icon><Monitor /></el-icon>
          <template #title><span>我的任务</span></template>
        </el-menu-item>

        <!-- QA -->
        <el-menu-item index="/qa" v-if="authStore.role === 'qa'">
          <el-icon><Finished /></el-icon>
          <template #title><span>质量检验</span></template>
        </el-menu-item>

        <!-- Warehouse -->
        <el-menu-item index="/inventory" v-if="authStore.hasRole(['admin', 'warehouse'])">
          <el-icon><HomeFilled /></el-icon>
          <template #title><span>仓储管理</span></template>
        </el-menu-item>

        <!-- Andon -->
        <el-menu-item index="/andon" v-if="authStore.hasRole(['admin', 'manager', 'maintenance', 'operator'])">
          <el-icon><Warning /></el-icon>
          <template #title><span>异常呼叫</span></template>
        </el-menu-item>

        <!-- AI -->
        <el-menu-item index="/ai-assistant">
          <el-icon><ChatDotRound /></el-icon>
          <template #title><span>AI助手</span></template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header glass-panel-header">
        <div class="header-left">
          <el-icon class="toggle-icon" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse"/><Expand v-else/>
          </el-icon>
          <span class="role-badge">
            <el-tag effect="dark" type="success" round>{{ authStore.roleName || 'Guest' }}</el-tag>
          </span>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click">
            <span class="user-dropdown">
              <el-avatar size="small" :icon="UserFilled"></el-avatar>
              <span class="username">{{ authStore.realName }}</span>
              <el-icon><CaretBottom /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人资料</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-transform" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../store/auth'
import { UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const authStore = useAuthStore()
const isCollapse = ref(false)

const handleLogout = () => {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
  background-color: var(--bg-color-dark);
  background-image:
    radial-gradient(at 0% 0%, rgba(59, 130, 246, 0.18) 0px, transparent 50%),
    radial-gradient(at 100% 0%, rgba(139, 92, 246, 0.15) 0px, transparent 50%),
    radial-gradient(at 100% 100%, rgba(14, 165, 233, 0.10) 0px, transparent 50%);
}

.glass-panel-dark {
  background: rgba(11, 16, 32, 0.75);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-right: 1px solid rgba(148, 163, 184, 0.08);
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  overflow-y: auto;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  border-bottom: 1px solid rgba(148, 163, 184, 0.08);
  gap: 12px;
}
.logo-icon {
  color: #3b82f6;
  background: rgba(59, 130, 246, 0.15);
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}
.logo h3 { margin: 0; font-weight: 700; white-space: nowrap; font-size: 16px; letter-spacing: 0.5px; }

.el-menu-vertical { border-right: none; padding: 16px 8px; background: transparent !important; }

:deep(.el-menu-item) {
  margin: 2px 4px;
  border-radius: 10px;
  height: 46px;
  line-height: 46px;
  color: var(--text-secondary) !important;
  font-weight: 500;
  transition: all 0.2s ease;
}

:deep(.el-menu-item .el-icon) {
  color: var(--text-secondary);
  font-size: 18px;
}

:deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(59, 130, 246, 0.18) 0%, rgba(59, 130, 246, 0.02) 100%) !important;
  color: #fff !important;
  position: relative;
}
:deep(.el-menu-item.is-active .el-icon) {
  color: #60a5fa;
}
:deep(.el-menu-item.is-active::before) {
  content: '';
  position: absolute;
  left: -10px;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 22px;
  background: linear-gradient(180deg, #60a5fa, #3b82f6);
  border-radius: 0 4px 4px 0;
}

:deep(.el-menu-item:hover) {
  background-color: rgba(59, 130, 246, 0.08) !important;
  color: #fff !important;
}
:deep(.el-menu-item:hover .el-icon) {
  color: #fff;
}

.glass-panel-header {
  background: rgba(11, 16, 32, 0.5);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1px solid rgba(148, 163, 184, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 24px;
  height: 64px;
}

.header-left { display: flex; align-items: center; gap: 16px; }
.toggle-icon {
  font-size: 20px;
  cursor: pointer;
  color: var(--text-secondary);
  transition: all 0.2s;
  padding: 6px;
  border-radius: 8px;
}
.toggle-icon:hover {
  color: var(--text-primary);
  background: rgba(59, 130, 246, 0.1);
}

:deep(.el-tag) {
  font-weight: 500 !important;
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  color: var(--text-primary);
  padding: 6px 10px;
  border-radius: 24px;
  transition: background 0.2s;
}
.user-dropdown:hover { background: rgba(59, 130, 246, 0.1); }
.user-dropdown .username {
  font-size: 14px;
  font-weight: 500;
}

.main-content { padding: 24px; overflow-x: hidden; }

.fade-transform-enter-active, .fade-transform-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.fade-transform-enter-from { opacity: 0; transform: translateY(8px); }
.fade-transform-leave-to { opacity: 0; transform: translateY(-8px); }
</style>