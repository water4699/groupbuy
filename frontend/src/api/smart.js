import request from './request'

export const getForecast = (params) => request.get('/smart/forecast', { params })
export const getRecommend = (params) => request.get('/smart/recommend', { params })
export const getCluster = (params) => request.get('/smart/cluster', { params })
export const getRestock = (params) => request.get('/smart/restock', { params })
