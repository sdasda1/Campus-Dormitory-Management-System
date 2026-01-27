package com.coding.service;

import com.coding.entity.Repair;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import java.util.List;

/**
 * <p>
 * 报修申请表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
public interface IRepairService {

    /**
     * 分页查询
     */
    PageResult<Repair> page(Long buildingId, Integer repairType, Integer status, RequestPage param);

    /**
     * 提交报修申请
     */
    R<String> add(Repair repair);

    /**
     * 更新报修信息
     */
    R<String> update(Repair repair);

    /**
     * 处理报修申请（开始处理）
     */
    R<String> handle(Long repairId, Long handlerId);

    /**
     * 完成报修
     */
    R<String> complete(Long repairId, String handleResult);

    /**
     * 取消报修申请
     */
    R<String> cancel(Long repairId);

    /**
     * 根据主键 id 查询
     */
    R<Repair> findById(long id);

    /**
     * 获取我的报修申请
     */
    R<List<Repair>> getMyRepairs(Long userId);

    /**
     * 评价报修服务
     */
    R<String> rate(Long repairId, Integer rating, String ratingComment);

    /**
     * 删除报修记录
     */
    R<String> delete(long id);
}
