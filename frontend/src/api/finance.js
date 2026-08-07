import request from '@/utils/request'

export function getReceiptList(params) {
  return request({
    url: '/receipt/list',
    method: 'get',
    params
  })
}

export function getReceiptByProject(projectId) {
  return request({
    url: `/receipt/byProject/${projectId}`,
    method: 'get'
  })
}

export function getReceiptDetail(id) {
  return request({
    url: `/receipt/detail/${id}`,
    method: 'get'
  })
}

export function saveReceipt(data) {
  return request({
    url: '/receipt/save',
    method: 'post',
    data
  })
}

export function updateReceipt(data) {
  return request({
    url: '/receipt/update',
    method: 'put',
    data
  })
}

export function deleteReceipt(id) {
  return request({
    url: `/receipt/delete/${id}`,
    method: 'delete'
  })
}

export function getPaymentList(params) {
  return request({
    url: '/payment/list',
    method: 'get',
    params
  })
}

export function getPaymentByProject(projectId) {
  return request({
    url: `/payment/byProject/${projectId}`,
    method: 'get'
  })
}

export function getPaymentDetail(id) {
  return request({
    url: `/payment/detail/${id}`,
    method: 'get'
  })
}

export function savePayment(data) {
  return request({
    url: '/payment/save',
    method: 'post',
    data
  })
}

export function updatePayment(data) {
  return request({
    url: '/payment/update',
    method: 'put',
    data
  })
}

export function deletePayment(id) {
  return request({
    url: `/payment/delete/${id}`,
    method: 'delete'
  })
}
