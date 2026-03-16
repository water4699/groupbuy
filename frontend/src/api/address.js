import request from './request'

export const getAddressList = userId => request.get('/addresses', { params: { userId } })
export const getAddressDetail = id => request.get(`/addresses/${id}`)
export const createAddress = data => request.post('/addresses', data)
export const updateAddress = (id, data) => request.put(`/addresses/${id}`, data)
export const deleteAddress = id => request.delete(`/addresses/${id}`)
export const setDefaultAddress = (userId, id) => request.put(`/addresses/${id}/default`, null, { params: { userId } })
export const getDefaultAddress = userId => request.get('/addresses/default', { params: { userId } })
