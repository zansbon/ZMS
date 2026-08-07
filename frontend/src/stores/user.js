import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const user = ref(JSON.parse(localStorage.getItem('user') || 'null'))
  const permissions = ref(JSON.parse(localStorage.getItem('permissions') || '[]'))

  const setUser = (userData) => {
    user.value = userData
    if (userData) {
      localStorage.setItem('user', JSON.stringify(userData))
    } else {
      localStorage.removeItem('user')
    }
  }

  const setPermissions = (perms) => {
    permissions.value = perms
    localStorage.setItem('permissions', JSON.stringify(perms))
  }

  const loadPermissions = async () => {
    if (!user.value?.id) {
      console.log('loadPermissions: 用户未登录，跳过加载权限')
      return
    }
    try {
      console.log('loadPermissions: 开始加载用户权限, userId:', user.value.id)
      const res = await request({ url: `/user/permission/${user.value.id}`, method: 'get' })
      if (res.code === 200) {
        setPermissions(res.data || [])
        console.log('loadPermissions: 权限加载成功, 数量:', res.data?.length || 0)
      } else {
        console.error('loadPermissions: 权限加载失败, code:', res.code)
      }
    } catch (e) {
      console.error('loadPermissions: 加载权限失败', e)
    }
  }

  const canView = (module) => {
    // 管理员拥有全部权限
    if (user.value?.roleId === 1 || user.value?.id === 1) return true
    // 如果没有权限数据，允许访问（避免权限未加载时无法访问）
    if (!permissions.value || permissions.value.length === 0) {
      console.log('canView: 权限为空，默认允许:', module)
      return true
    }
    const perm = permissions.value.find(p => p.module === module)
    const result = perm ? perm.canView : false
    console.log('canView:', module, '结果:', result, '权限:', perm)
    return result
  }

  const canAdd = (module) => {
    // 管理员拥有全部权限
    if (user.value?.roleId === 1 || user.value?.id === 1) return true
    // 如果没有权限数据，默认不允许（安全考虑）
    if (!permissions.value || permissions.value.length === 0) {
      console.log('canAdd: 权限为空，默认不允许:', module)
      return false
    }
    const perm = permissions.value.find(p => p.module === module)
    const result = perm ? perm.canAdd : false
    console.log('canAdd:', module, '结果:', result, '权限:', perm)
    return result
  }

  const canEdit = (module) => {
    // 管理员拥有全部权限
    if (user.value?.roleId === 1 || user.value?.id === 1) return true
    // 如果没有权限数据，默认不允许（安全考虑）
    if (!permissions.value || permissions.value.length === 0) {
      console.log('canEdit: 权限为空，默认不允许:', module)
      return false
    }
    const perm = permissions.value.find(p => p.module === module)
    const result = perm ? perm.canEdit : false
    console.log('canEdit:', module, '结果:', result, '权限:', perm)
    return result
  }

  const canDelete = (module) => {
    // 管理员拥有全部权限
    if (user.value?.roleId === 1 || user.value?.id === 1) return true
    // 如果没有权限数据，默认不允许（安全考虑）
    if (!permissions.value || permissions.value.length === 0) {
      console.log('canDelete: 权限为空，默认不允许:', module)
      return false
    }
    const perm = permissions.value.find(p => p.module === module)
    const result = perm ? perm.canDelete : false
    console.log('canDelete:', module, '结果:', result, '权限:', perm)
    return result
  }

  const logout = () => {
    setUser(null)
    setPermissions([])
    localStorage.removeItem('permissions')
  }

  const isAdmin = computed(() => user.value?.roleId === 1 || user.value?.id === 1)

  return { user, permissions, setUser, setPermissions, loadPermissions, canView, canAdd, canEdit, canDelete, logout, isAdmin }
})
