import request from './request'

export const getProductList = params => request.get('/products', { params })
export const getProductDetail = id => request.get(`/products/${id}`)
export const createProduct = data => request.post('/products', data)
export const updateProduct = (id, data) => request.put(`/products/${id}`, data)
export const deleteProduct = id => request.delete(`/products/${id}`)
export const updateProductStatus = (id, status) => request.put(`/products/${id}/status`, null, { params: { status } })
export const getHotProducts = (limit = 10) => request.get('/products/hot', { params: { limit } })
