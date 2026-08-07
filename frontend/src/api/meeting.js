import request from '@/utils/request'

export const getMeetingList = (params) => request({ url: '/meeting-minutes/list', method: 'get', params })
export const saveMeeting = (data) => request({ url: '/meeting-minutes/save', method: 'post', data })
export const deleteMeeting = (id) => request({ url: `/meeting-minutes/delete/${id}`, method: 'delete' })
