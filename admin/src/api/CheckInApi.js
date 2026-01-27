import { Axios } from '@/api/index'

/**
 * 入住管理 API
 */
export const CheckInApi = {
  /**
   * 分页查询入住记录
   * @param {Object} params - { page, size, buildingId, roomId, status }
   */
  page: (params) => Axios.get('/admin/checkin/page', { params }),

  /**
   * 学生入住登记
   * @param {Object} data - 入住信息
   */
  add: (data) => Axios.post('/admin/checkin/add', data),

  /**
   * 学生退宿
   * @param {Number} checkInId - 入住记录ID
   */
  checkout: (checkInId) => Axios.post('/admin/checkin/checkout', null, { params: { checkInId } }),

  /**
   * 获取入住详情
   * @param {Number} id - 入住记录ID
   */
  detail: (id) => Axios.get('/admin/checkin/detail', { params: { id } }),

  /**
   * 获取当前学生的入住信息
   * @param {Number} userId - 用户ID
   */
  my: (userId) => Axios.get('/admin/checkin/my', { params: { userId } }),

  /**
   * 删除入住记录
   * @param {Number} id - 记录ID
   */
  delete: (id) => Axios.get('/admin/checkin/delete', { params: { id } }),

  /**
   * 获取房间已占用床位
   * @param {Number} roomId - 房间ID
   */
  occupiedBeds: (roomId) => Axios.get('/admin/checkin/occupiedBeds', { params: { roomId } })
}
