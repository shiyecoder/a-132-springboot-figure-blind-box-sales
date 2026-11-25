import request from '../utils/request'

// 获取用户地址列表
export function getAddressList(userId) { return request.get(`/api/address/list/${userId}`) }
// 根据ID查询地址
export function getAddressById(id) { return request.get(`/api/address/${id}`) }
// 新增地址
export function addAddress(data) { return request.post('/api/address', data) }
// 修改地址
export function updateAddress(data) { return request.put('/api/address', data) }
// 删除地址
export function deleteAddress(id) { return request.delete(`/api/address/${id}`) }
