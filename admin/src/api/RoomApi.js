import { Axios } from '@/api/index'

/**
 * 房间管理 API
 */
export const RoomApi = {
  /**
   * 分页查询房间
   * @param {Object} params - { page, size, buildingId, floor, status }
   */
  page: (params) => Axios.get('/admin/room/page', { params }),

  /**
   * 获取房间列表（按宿舍楼筛选）
   * @param {Number} buildingId - 宿舍楼ID（可选）
   */
  list: (buildingId) => Axios.get('/admin/room/list', { params: { buildingId } }),

  /**
   * 获取可入住房间列表
   * @param {Number} buildingId - 宿舍楼ID（可选）
   */
  available: (buildingId) => Axios.get('/admin/room/available', { params: { buildingId } }),

  /**
   * 新增房间
   * @param {Object} data - 房间信息
   */
  add: (data) => Axios.post('/admin/room/add', data),

  /**
   * 更新房间
   * @param {Object} data - 房间信息
   */
  update: (data) => Axios.post('/admin/room/update', data),

  /**
   * 删除房间
   * @param {Number} id - 房间ID
   */
  delete: (id) => Axios.get('/admin/room/delete', { params: { id } }),

  /**
   * 获取房间详情
   * @param {Number} id - 房间ID
   */
  detail: (id) => Axios.get('/admin/room/detail', { params: { id } })
}
