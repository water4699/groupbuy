import request from './request'

export const login = data => request.post('/auth/login', data)
export const register = data => request.post('/auth/register', data)
export const getUserInfo = userId => request.get('/user/info', { params: { userId } })
export const checkUsername = username => request.get('/auth/check-username', { params: { username } })
