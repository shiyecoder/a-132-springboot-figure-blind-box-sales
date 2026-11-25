import request from '../utils/request'

// 获取菜单列表
export function getMenuList() { return request.get('/api/menu/list') }
// 获取菜单树
export function getMenuTree() { return request.get('/api/menu/tree') }
// 根据ID查询菜单
export function getMenuById(id) { return request.get(`/api/menu/${id}`) }
// 新增菜单
export function addMenu(data) { return request.post('/api/menu', data) }
// 修改菜单
export function updateMenu(data) { return request.put('/api/menu', data) }
// 删除菜单
export function deleteMenu(id) { return request.delete(`/api/menu/${id}`) }
// 根据角色ID获取菜单
export function getMenuByRoleId(roleId) { return request.get(`/api/menu/role/${roleId}`) }
