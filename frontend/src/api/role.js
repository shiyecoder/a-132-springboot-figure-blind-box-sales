import request from '../utils/request'

// 分页查询角色
export function getRolePage(params) { return request.get('/api/role/page', { params }) }
// 获取角色列表
export function getRoleList() { return request.get('/api/role/list') }
// 根据ID查询角色
export function getRoleById(id) { return request.get(`/api/role/${id}`) }
// 新增角色
export function addRole(data) { return request.post('/api/role', data) }
// 修改角色
export function updateRole(data) { return request.put('/api/role', data) }
// 删除角色
export function deleteRole(id) { return request.delete(`/api/role/${id}`) }
// 分配菜单
export function assignMenus(data) { return request.post('/api/role/assignMenus', data) }
// 获取角色菜单ID列表
export function getMenuIds(roleId) { return request.get(`/api/role/menuIds/${roleId}`) }
