import request from '../utils/request'

// 分页查询分类
export function getCategoryPage(params) { return request.get('/api/category/page', { params }) }
// 获取分类列表
export function getCategoryList() { return request.get('/api/category/list') }
// 根据ID查询分类
export function getCategoryById(id) { return request.get(`/api/category/${id}`) }
// 新增分类
export function addCategory(data) { return request.post('/api/category', data) }
// 修改分类
export function updateCategory(data) { return request.put('/api/category', data) }
// 删除分类
export function deleteCategory(id) { return request.delete(`/api/category/${id}`) }
