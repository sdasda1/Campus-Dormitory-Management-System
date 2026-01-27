import { Axios } from '@/api/index'

/**
 * 宿舍评分 API
 */
export const RoomScoreApi = {
  /**
   * 分页查询评分记录
   * @param {Object} params - { page, size, buildingId, roomId }
   */
  page: (params) => Axios.get('/admin/score/page', { params }),

  /**
   * 新增评分
   * @param {Object} data - 评分信息
   */
  add: (data) => Axios.post('/admin/score/add', data),

  /**
   * 更新评分
   * @param {Object} data - 评分信息
   */
  update: (data) => Axios.post('/admin/score/update', data),

  /**
   * 获取评分详情
   * @param {Number} id - 评分ID
   */
  detail: (id) => Axios.get('/admin/score/detail', { params: { id } }),

  /**
   * 获取房间的评分历史
   * @param {Number} roomId - 房间ID
   */
  room: (roomId) => Axios.get('/admin/score/room', { params: { roomId } }),

  /**
   * 获取评分排行榜
   * @param {Number} buildingId - 宿舍楼ID（可选）
   * @param {Number} limit - 数量限制（默认10）
   */
  ranking: (buildingId, limit = 10) => Axios.get('/admin/score/ranking', { 
    params: { buildingId, limit } 
  }),

  /**
   * 删除评分记录
   * @param {Number} id - 记录ID
   */
  delete: (id) => Axios.get('/admin/score/delete', { params: { id } })
}
