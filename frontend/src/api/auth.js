import request from '@/utils/request'

export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

export function getRoles() {
  return request({
    url: '/auth/roles',
    method: 'get'
  })
}

export function getUserInfo() {
  return request({
    url: '/users/info',
    method: 'get'
  })
}

export function getUserPage(params) {
  return request({
    url: '/users/page',
    method: 'get',
    params
  })
}

export function getUserById(id) {
  return request({
    url: `/users/${id}`,
    method: 'get'
  })
}

export function updateUserStatus(id, status) {
  return request({
    url: `/users/${id}/status`,
    method: 'put',
    params: { status }
  })
}

export function resetPassword(id, newPassword) {
  return request({
    url: `/users/${id}/reset-password`,
    method: 'put',
    params: { newPassword }
  })
}

export function assignRole(id, roleId) {
  return request({
    url: `/users/${id}/assign-role`,
    method: 'put',
    params: { roleId }
  })
}

export function logout() {
  return Promise.resolve({ code: 200, message: '退出成功' })
}
