import request from '@/utils/request'

export function getContractList(params) {
  return request({
    url: '/contract/list',
    method: 'get',
    params
  })
}

export function getAllContracts() {
  return request({
    url: '/contract/all',
    method: 'get'
  })
}

export function getContractDetail(id) {
  return request({
    url: `/contract/detail/${id}`,
    method: 'get'
  })
}

export function saveContract(data) {
  return request({
    url: '/contract/save',
    method: 'post',
    data
  })
}

export function updateContract(data) {
  return request({
    url: '/contract/update',
    method: 'put',
    data
  })
}

export function deleteContract(id) {
  return request({
    url: `/contract/delete/${id}`,
    method: 'delete'
  })
}
