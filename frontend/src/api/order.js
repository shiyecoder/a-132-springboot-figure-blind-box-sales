import request from '../utils/request'

// 分页查询订单
export function getOrderPage(params) { return request.get('/api/order/page', { params }) }
// 根据ID查询订单
export function getOrderById(id) { return request.get(`/api/order/${id}`) }
// 创建订单
export function createOrder(data) { return request.post('/api/order', data) }
// 支付订单（传入userId、payPassword、payMethod）
export function payOrder(id, data) { return request.put(`/api/order/pay/${id}`, data) }
// 发货（传入expressCompany、expressNo）
export function deliverOrder(id, data) { return request.put(`/api/order/deliver/${id}`, data) }
// 完成订单
export function finishOrder(id) { return request.put(`/api/order/finish/${id}`) }
// 取消订单
export function cancelOrder(id) { return request.put(`/api/order/cancel/${id}`) }
// 删除订单
export function deleteOrder(id) { return request.delete(`/api/order/${id}`) }
// 订单总数
export function getOrderCount() { return request.get('/api/order/count') }
// 订单总金额
export function getOrderSumAmount() { return request.get('/api/order/sumAmount') }
// 按日期统计订单数量
export function getOrderCountByDate(days) { return request.get('/api/order/countByDate', { params: { days } }) }
// 按日期统计销售额
export function getSalesByDate(days) { return request.get('/api/order/salesByDate', { params: { days } }) }
// 按状态统计订单数量
export function getOrderCountByStatus() { return request.get('/api/order/countByStatus') }
