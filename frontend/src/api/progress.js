import request from '@/utils/request'

export function getProgressList(params) {
  return request({
    url: '/progress/list',
    method: 'get',
    params
  })
}

export function getProgressByProject(projectId) {
  return request({
    url: `/progress/byProject/${projectId}`,
    method: 'get'
  })
}

export function getProgressDetail(id) {
  return request({
    url: `/progress/detail/${id}`,
    method: 'get'
  })
}

export function saveProgress(data) {
  return request({
    url: '/progress/save',
    method: 'post',
    data
  })
}

export function updateProgress(data) {
  return request({
    url: '/progress/update',
    method: 'put',
    data
  })
}

export function deleteProgress(id) {
  return request({
    url: `/progress/delete/${id}`,
    method: 'delete'
  })
}
