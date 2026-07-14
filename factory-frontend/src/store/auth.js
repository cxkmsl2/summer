import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, logout as logoutApi } from '../api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const role = computed(() => userInfo.value?.roleCode || '')
  const roleName = computed(() => userInfo.value?.roleName || '')
  const realName = computed(() => userInfo.value?.realName || '')
  const userId = computed(() => userInfo.value?.userId || null)
  const isAdmin = computed(() => role.value === 'admin')

  const hasRole = (roles) => {
    if (!roles || roles.length === 0) return true
    return roles.includes(role.value)
  }

  async function login(username, password, captchaKey, captchaCode) {
    const res = await loginApi({ username, password, captchaKey, captchaCode })
    // res could be { code, token, userId, ... } or { code, data: { token, userId, ... } }
    const raw = res.data && (res.data.token || res.data.userId) ? res.data : res
    const tokenValue = raw.token
    if (!tokenValue) {
      // eslint-disable-next-line no-console
      console.error('[auth] login succeeded but no token found in response', res)
      throw new Error(raw.msg || '登录失败：响应中缺少 token')
    }
    token.value = tokenValue
    userInfo.value = {
      userId: raw.userId,
      roleId: raw.roleId,
      roleCode: raw.roleCode,
      roleName: raw.roleName,
      realName: raw.realName
    }
    localStorage.setItem('token', tokenValue)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    return res
  }

  async function logout() {
    try {
      await logoutApi()
    } catch (e) {
      // ignore
    }
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return { token, userInfo, isLoggedIn, role, roleName, realName, userId, isAdmin, hasRole, login, logout }
})