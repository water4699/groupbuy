import request from './request'

export const getActivityList = params => request.get('/activities', { params })
export const getActivityDetail = id => request.get(`/activities/${id}`)
export const createActivity = data => request.post('/activities', data)
export const updateActivity = (id, data) => request.put(`/activities/${id}`, data)
export const startActivity = id => request.put(`/activities/${id}/start`)
export const endActivity = id => request.put(`/activities/${id}/end`)
