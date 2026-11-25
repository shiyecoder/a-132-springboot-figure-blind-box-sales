import request from '../utils/request'

// 分页查询公告
export function getNoticePage(params) { return request.get('/api/notice/page', { params }) }
// 根据ID查询公告
export function getNoticeById(id) { return request.get(`/api/notice/${id}`) }
// 新增公告
export function addNotice(data) { return request.post('/api/notice', data) }
// 修改公告
export function updateNotice(data) { return request.put('/api/notice', data) }
// 删除公告
export function deleteNotice(id) { return request.delete(`/api/notice/${id}`) }
// 获取活动公告列表
export function getActiveNotices() { return request.get('/api/notice/active') }
