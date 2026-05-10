import request from './index'

/**
 * 获取当前用户信息
 */
export function getProfile() {
  return request.get('/users/profile')
}

/**
 * 更新当前用户信息
 */
export function updateProfile(data) {
  return request.put('/users/profile', data)
}

/**
 * 获取所有用户列表
 */
export function getAllUsers() {
  return request.get('/users')
}

/**
 * 更新用户角色
 */
export function updateUserRole(userId, role) {
  return request.put('/users/role', { userId, role })
}

/**
 * 更新用户状态
 */
export function updateUserStatus(userId, status) {
  return request.put('/users/status', { userId, status })
}

/**
 * 根据ID获取用户信息
 */
export function getUserById(id) {
  return request.get(`/users/${id}`)
}

/**
 * 分页查询操作审计日志
 */
export function getOperationLogs(params) {
  return request.get('/operation-logs', { params })
}

/**
 * 获取操作类型列表
 */
export function getOperationTypes() {
  return request.get('/operation-logs/types')
}
