import request from '../utils/request'

// 用户登录
export function login(data) { return request.post('/api/user/login', data) }
// 用户注册
export function register(data) { return request.post('/api/user/register', data) }
// 分页查询用户
export function getUserPage(params) { return request.get('/api/user/page', { params }) }
// 根据ID查询用户
export function getUserById(id) { return request.get(`/api/user/${id}`) }
// 新增用户
export function addUser(data) { return request.post('/api/user', data) }
// 修改用户
export function updateUser(data) { return request.put('/api/user', data) }
// 删除用户
export function deleteUser(id) { return request.delete(`/api/user/${id}`) }
// 修改密码
export function updatePassword(data) { return request.put('/api/user/password', data) }
// 用户总数
export function getUserCount() { return request.get('/api/user/count') }
// 充值余额
export function rechargeBalance(data) { return request.put('/api/user/recharge', data) }
// 设置支付密码
export function setPayPassword(data) { return request.put('/api/user/payPassword', data) }
// 获取余额信息
export function getBalance(id) { return request.get(`/api/user/balance/${id}`) }
