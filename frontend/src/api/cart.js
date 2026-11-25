import request from '../utils/request'

// 获取用户购物车列表
export function getCartList(userId) { return request.get(`/api/cart/list/${userId}`) }
// 添加购物车
export function addCart(data) { return request.post('/api/cart', data) }
// 修改购物车
export function updateCart(data) { return request.put('/api/cart', data) }
// 删除购物车项
export function deleteCart(id) { return request.delete(`/api/cart/${id}`) }
// 清空用户购物车
export function clearCart(userId) { return request.delete(`/api/cart/clear/${userId}`) }
