import { Axios } from '@/api/index'

/**
 * 报修管理 API
 */
export const RepairApi = {
  /**
   * 分页查询报修记录
   * @param {Object} params - { page, size, buildingId, repairType, status }
   */
  page: (params) => Axios.get('/admin/repair/page', { params }),

  /**
   * 提交报修申请
   * @param {Object} data - 报修信息
   */
  add: (data) => Axios.post('/admin/repair/add', data),

  /**
   * 更新报修信息
   * @param {Object} data - 报修信息
   */
  update: (data) => Axios.post('/admin/repair/update', data),

  /**
   * 处理报修申请
   * @param {Number} repairId - 报修ID
   * @param {Number} handlerId - 处理人ID
   */
  handle: (repairId, handlerId) => Axios.post('/admin/repair/handle', null, { 
    params: { repairId, handlerId } 
  }),

  /**
   * 完成报修
   * @param {Number} repairId - 报修ID
   * @param {String} handleResult - 处理结果说明
   */
  complete: (repairId, handleResult) => Axios.post('/admin/repair/complete', null, { 
    params: { repairId, handleResult } 
  }),

  /**
   * 取消报修申请
   * @param {Number} repairId - 报修ID
   */
  cancel: (repairId) => Axios.get('/admin/repair/cancel', { params: { repairId } }),

  /**
   * 获取报修详情
   * @param {Number} id - 报修ID
   */
  detail: (id) => Axios.get('/admin/repair/detail', { params: { id } }),

  /**
   * 获取我的报修申请
   * @param {Number} userId - 用户ID
   */
  my: (userId) => Axios.get('/admin/repair/my', { params: { userId } }),

  /**
   * 评价报修服务
   * @param {Number} repairId - 报修ID
   * @param {Number} rating - 评分(1-5)
   * @param {String} ratingComment - 评价内容
   */
  rate: (repairId, rating, ratingComment) => Axios.post('/admin/repair/rate', null, { 
    params: { repairId, rating, ratingComment } 
  }),

  /**
   * 删除报修记录
   * @param {Number} id - 记录ID
   */
  delete: (id) => Axios.get('/admin/repair/delete', { params: { id } })
}
