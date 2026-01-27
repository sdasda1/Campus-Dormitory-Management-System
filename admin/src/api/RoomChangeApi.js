import { Axios } from '@/api/index'

/**
 * 换宿申请 API
 */
export const RoomChangeApi = {
  /**
   * 分页查询换宿申请
   * @param {Object} params - { page, size, status }
   */
  page: (params) => Axios.get('/admin/roomchange/page', { params }),

  /**
   * 提交换宿申请
   * @param {Object} data - { userId, oldRoomId, newRoomId, reason }
   */
  apply: (data) => Axios.post('/admin/roomchange/apply', data),

  /**
   * 审核换宿申请
   * @param {Number} changeId - 申请ID
   * @param {Number} status - 状态：1-通过，2-拒绝
   * @param {Number} reviewerId - 审核人ID
   * @param {String} reviewRemark - 审核意见
   */
  review: (changeId, status, reviewerId, reviewRemark) => Axios.post('/admin/roomchange/review', null, { 
    params: { changeId, status, reviewerId, reviewRemark } 
  }),

  /**
   * 获取我的换宿申请
   * @param {Number} userId - 用户ID
   */
  my: (userId) => Axios.get('/admin/roomchange/my', { params: { userId } }),

  /**
   * 删除换宿申请
   * @param {Number} id - 记录ID
   */
  delete: (id) => Axios.get('/admin/roomchange/delete', { params: { id } })
}
