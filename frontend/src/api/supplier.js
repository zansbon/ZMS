import request from '@/utils/request'

export const getSupplierList = (params) => request({ url: '/supplier/list', method: 'get', params })
export const saveSupplier = (data) => request({ url: '/supplier/save', method: 'post', data })
export const deleteSupplier = (id) => request({ url: `/supplier/delete/${id}`, method: 'delete' })
