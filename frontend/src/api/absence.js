import request from '@/utils/request'

export const getAbsenceList = (params) => request({ url: '/absence-record/list', method: 'get', params })
export const saveAbsence = (data) => request({ url: '/absence-record/save', method: 'post', data })
export const deleteAbsence = (id) => request({ url: `/absence-record/delete/${id}`, method: 'delete' })
