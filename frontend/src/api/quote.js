import request from '@/utils/request'

export const getQuoteProjectList = (params) => request({ url: '/quote-project/list', method: 'get', params })
export const saveQuoteProject = (data) => request({ url: '/quote-project/save', method: 'post', data })
export const deleteQuoteProject = (id) => request({ url: `/quote-project/delete/${id}`, method: 'delete' })
export const getQuoteItems = (projectId) => request({ url: '/quote-project/items', method: 'get', params: { projectId } })
export const saveQuoteItem = (data) => request({ url: '/quote-project/save-item', method: 'post', data })
export const deleteQuoteItem = (id) => request({ url: `/quote-project/delete-item/${id}`, method: 'delete' })
