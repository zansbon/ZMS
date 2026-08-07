import request from '@/utils/request'

export const getCustomerList = (params) => request({ url: '/customer/list', method: 'get', params })
export const saveCustomer = (data) => request({ url: '/customer/save', method: 'post', data })
export const deleteCustomer = (id) => request({ url: `/customer/delete/${id}`, method: 'delete' })
export const getCustomerPersons = (customerId) => request({ url: '/customer/persons', method: 'get', params: { customerId } })
export const saveCustomerPerson = (data) => request({ url: '/customer/save', method: 'post', data })
export const deleteCustomerPerson = (id) => request({ url: `/customer/delete/${id}`, method: 'delete' })
