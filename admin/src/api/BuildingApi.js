import { Axios } from '@/api/index'

/**
 * 宿舍楼管理 API
 */
export const BuildingApi = {
  /**
   * 分页查询宿舍楼
   * @param {Object} params - { page, size, status, genderType }
   */
  page: (params) => Axios.get('/admin/building/page', { params }),

  /**
   * 获取全部宿舍楼列表（用于下拉选择）
   * @param {Number} managerId - 宿管员ID（可选，传入则只返回该宿管员管辖的宿舍楼）
   */
  list: (managerId) => Axios.get('/admin/building/list', { params: { managerId } }),

  /**
   * 新增宿舍楼
   * @param {Object} data - 宿舍楼信息
   */
  add: (data) => Axios.post('/admin/building/add', data),

  /**
   * 更新宿舍楼
   * @param {Object} data - 宿舍楼信息
   */
  update: (data) => Axios.post('/admin/building/update', data),

  /**
   * 删除宿舍楼
   * @param {Number} id - 宿舍楼ID
   */
  delete: (id) => Axios.get('/admin/building/delete', { params: { id } }),

  /**
   * 获取宿舍楼详情
   * @param {Number} id - 宿舍楼ID
   */
  detail: (id) => Axios.get('/admin/building/detail', { params: { id } })
}
