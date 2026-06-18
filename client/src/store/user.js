import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getUserInfo } from '@/api/auth'

/**
 * 用户状态管理
 */
export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const permissions = ref(JSON.parse(localStorage.getItem('permissions') || '[]'))

  // 是否已登录
  const isLoggedIn = computed(() => !!token.value)

  // 用户名
  const username = computed(() => userInfo.value.username || '')

  // 真实姓名
  const realName = computed(() => userInfo.value.realName || '')

  // 检查权限
  const hasPermission = (perm) => {
    return permissions.value.includes(perm) || permissions.value.includes('*:*:*')
  }

  // 登录
  const login = async (loginForm) => {
    const res = await loginApi(loginForm)
    token.value = res.data.token
    userInfo.value = res.data.userInfo
    permissions.value = res.data.permissions || []
    localStorage.setItem('token', token.value)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    localStorage.setItem('permissions', JSON.stringify(permissions.value))
    return res
  }

  // 退出登录
  const logout = () => {
    token.value = ''
    userInfo.value = {}
    permissions.value = []
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('permissions')
  }

  return { token, userInfo, permissions, isLoggedIn, username, realName, hasPermission, login, logout }
})
