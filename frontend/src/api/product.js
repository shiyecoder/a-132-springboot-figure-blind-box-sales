import request from '../utils/request'

// 分页查询商品
export function getProductPage(params) { return request.get('/api/product/page', { params }) }
// 根据ID查询商品
export function getProductById(id) { return request.get(`/api/product/${id}`) }
// 新增商品
export function addProduct(data) { return request.post('/api/product', data) }
// 修改商品
export function updateProduct(data) { return request.put('/api/product', data) }
// 删除商品
export function deleteProduct(id) { return request.delete(`/api/product/${id}`) }
// 商品总数
export function getProductCount() { return request.get('/api/product/count') }
// 分类销量统计
export function getCategorySales() { return request.get('/api/product/categorySales') }
// 销量排行
export function getTopSales(limit) { return request.get('/api/product/topSales', { params: { limit } }) }
