import request from '@/utils/request'

export const getMaterialApplyList = (params) => request({ url: '/material-apply/list', method: 'get', params })
export const saveMaterialApply = (data) => request({ url: '/material-apply/save', method: 'post', data })
export const deleteMaterialApply = (id) => request({ url: `/material-apply/delete/${id}`, method: 'delete' })
export const getMaterialCostList = (params) => request({ url: '/material-cost/list', method: 'get', params })
export const saveMaterialCost = (data) => request({ url: '/material-cost/save', method: 'post', data })
export const deleteMaterialCost = (id) => request({ url: `/material-cost/delete/${id}`, method: 'delete' })
