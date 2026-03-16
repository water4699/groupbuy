import request from './request'

// 根据角色获取订单列表
export const getOrderList = params => request.get('/admin/orders', { params })
export const getUserOrders = params => request.get('/user/orders', { params })
export const getLeaderOrders = params => request.get('/leader/orders', { params })

export const getOrderDetail = id => request.get(`/orders/${id}`)
export const createOrder = data => request.post('/orders', data)
export const payOrder = id => request.put(`/orders/${id}/pay`)
export const cancelOrder = id => request.put(`/orders/${id}/cancel`)
export const deliverOrder = id => request.put(`/orders/${id}/deliver`)
export const confirmOrder = id => request.put(`/orders/${id}/confirm`)
export const completeOrder = id => request.put(`/orders/${id}/complete`)
