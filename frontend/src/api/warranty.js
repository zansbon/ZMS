import request from '@/utils/request'

// 创建工单（提单）
export const createOrder = (data) => request({ url: '/warranty/create', method: 'post', data })

// 获取工单列表
export const getOrderList = (params) => request({ url: '/warranty/list', method: 'get', params })

// 获取工单详情
export const getOrderDetail = (id) => request({ url: `/warranty/detail/${id}`, method: 'get' })

// 回单
export const returnOrder = (data) => request({ url: '/warranty/return-order', method: 'post', data })

// 申请转派
export const transferApply = (data) => request({ url: '/warranty/transfer-apply', method: 'post', data })

// 转派审批
export const transferApprove = (data) => request({ url: '/warranty/transfer-approve', method: 'post', data })

// 批量转派审批
export const transferApproveBatch = (data) => request({ url: '/warranty/transfer-approve-batch', method: 'post', data })

// 挂单
export const hangOrder = (data) => request({ url: '/warranty/hang', method: 'post', data })

// 恢复工单
export const resumeOrder = (data) => request({ url: '/warranty/resume', method: 'post', data })

// 质检评价
export const evaluateOrder = (data) => request({ url: '/warranty/evaluate', method: 'post', data })

// 获取统计数据
export const getStatistics = () => request({ url: '/warranty/statistics', method: 'get' })

// 人员业绩统计
export const getPerformance = (params) => request({ url: '/warranty/performance', method: 'get', params })

// 保存附件记录
export const saveAttachments = (data) => request({ url: '/warranty/save-attachments', method: 'post', data })

// 获取流程配置
export const getFlowConfig = () => request({ url: '/repair-flow-config/list', method: 'get' })

// 保存流程配置
export const saveFlowConfig = (data) => request({ url: '/repair-flow-config/save', method: 'post', data })

// 获取用户列表
export const getUserList = () => request({ url: '/user/list', method: 'get' })
