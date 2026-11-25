import request from '../utils/request'

// 分页查询盲盒
export function getBlindBoxPage(params) { return request.get('/api/blindbox/page', { params }) }
// 根据ID查询盲盒
export function getBlindBoxById(id) { return request.get(`/api/blindbox/${id}`) }
// 新增盲盒
export function addBlindBox(data) { return request.post('/api/blindbox', data) }
// 修改盲盒
export function updateBlindBox(data) { return request.put('/api/blindbox', data) }
// 删除盲盒
export function deleteBlindBox(id) { return request.delete(`/api/blindbox/${id}`) }
// 获取活动中的盲盒
export function getActiveBlindBox() { return request.get('/api/blindbox/active') }
// 保存盲盒商品关联
export function saveBlindBoxProducts(data) { return request.post('/api/blindbox/products', data) }
// 抽盲盒（需要userId和payPassword）
export function drawBlindBox(seriesId, data) { return request.post(`/api/blindbox/draw/${seriesId}`, data) }
