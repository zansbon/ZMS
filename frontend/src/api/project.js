import request from '@/utils/request'

// 转换日期格式为 YYYY-MM-DD
const formatDateForSubmit = (date) => {
  if (!date) return null
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

export function getProjectList(params) {
  return request({
    url: '/project/list',
    method: 'get',
    params
  })
}

export function getAllProjects() {
  return request({
    url: '/project/all',
    method: 'get'
  })
}

export function getProjectDetail(id) {
  return request({
    url: `/project/detail/${id}`,
    method: 'get'
  })
}

export function saveProject(data) {
  // 转换日期格式
  const submitData = {
    ...data,
    startDate: formatDateForSubmit(data.startDate),
    endDate: formatDateForSubmit(data.endDate)
  }
  return request({
    url: '/project/save',
    method: 'post',
    data: submitData
  })
}

export function updateProject(data) {
  // 转换日期格式
  const submitData = {
    ...data,
    startDate: formatDateForSubmit(data.startDate),
    endDate: formatDateForSubmit(data.endDate)
  }
  return request({
    url: '/project/update',
    method: 'put',
    data: submitData
  })
}

export function deleteProject(id) {
  return request({
    url: `/project/delete/${id}`,
    method: 'delete'
  })
}