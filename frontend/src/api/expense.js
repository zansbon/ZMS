import request from '@/utils/request'

export function getMyExpenseList(userId) {
  return request({
    url: '/expense/list',
    method: 'get',
    params: { userId }
  })
}

export function getPendingList() {
  return request({
    url: '/expense/pending',
    method: 'get'
  })
}

export function getAllExpenseList(params) {
  return request({
    url: '/expense/list',
    method: 'get',
    params
  })
}

export function createExpense(data) {
  return request({
    url: '/expense/save',
    method: 'post',
    data
  })
}

export function updateExpense(id, data) {
  return request({
    url: `/expense/update/${id}`,
    method: 'put',
    data
  })
}

export function deleteExpense(id) {
  return request({
    url: `/expense/delete/${id}`,
    method: 'delete'
  })
}

export function approveExpense(id, action) {
  return request({
    url: `/expense/approve/${id}`,
    method: 'post',
    params: { action }
  })
}
