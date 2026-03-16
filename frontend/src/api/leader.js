import request from './request'

export const applyLeader = data => request.post('/leader/apply', data)
export const getLeaderProfile = userId => request.get('/leader/profile', { params: { userId } })
export const getLeaderDetail = id => request.get(`/leaders/${id}`)
export const getLeaderList = params => request.get('/admin/leaders', { params })
export const getPendingLeaders = () => request.get('/admin/leaders/pending')
export const auditLeader = (id, approved, remark) => request.put(`/admin/leaders/${id}/audit`, null, { params: { approved, remark } })
export const getLeaderRanking = (limit = 10) => request.get('/leaders/ranking', { params: { limit } })
