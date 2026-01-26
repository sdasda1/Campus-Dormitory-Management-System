import { Axios } from '@/api/index'

/**
 * 用户管理 API
 */
export const UserApi = {
  /**
   * 分页查询用户
   * @param {Object} params - { page, size, role, status }
   */
  page: (params) => Axios.get('/admin/user/page', { params }),

  /**
   * 新增用户
   * @param {Object} data - 用户信息
   */
  add: (data) => Axios.post('/admin/user/add', data),

  /**
   * 更新用户
   * @param {Object} data - 用户信息
   */
  update: (data) => Axios.post('/admin/user/update', data),

  /**
   * 删除用户
   * @param {Number} id - 用户ID
   */
  delete: (id) => Axios.get('/admin/user/delete', { params: { id } }),

  /**
   * 获取用户详情
   * @param {Number} id - 用户ID
   */
  detail: (id) => Axios.get('/admin/user/detail', { params: { id } }),

  /**
   * 获取用户列表（用于下拉选择）
   * @param {Number} role - 角色筛选（可选）
   */
  list: (role) => Axios.get('/admin/user/page', { params: { page: 1, size: 1000, role } }),

  /**
   * 更新个人信息（用户自己修改）
   * @param {Object} data - { userId, username, realName, phone, email, gender }
   */
  updateProfile: (data) => Axios.post('/admin/user/updateProfile', data),

  /**
   * 修改密码
   * @param {Object} data - { userId, oldPassword, newPassword }
   */
  changePassword: (data) => Axios.post('/admin/user/changePassword', null, { params: data })
}
