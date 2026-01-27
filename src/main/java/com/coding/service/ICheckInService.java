package com.coding.service;

import com.coding.entity.CheckIn;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;

/**
 * <p>
 * 入住记录表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
public interface ICheckInService {

    /**
     * 分页查询
     */
    PageResult<CheckIn> page(Long buildingId, Long roomId, Integer status, RequestPage param);

    /**
     * 学生入住登记
     */
    R<String> add(CheckIn checkIn);

    /**
     * 学生退宿
     */
    R<String> checkout(Long checkInId);

    /**
     * 根据主键 id 查询
     */
    R<CheckIn> findById(long id);

    /**
     * 获取当前学生的入住信息
     */
    R<CheckIn> getMyCheckIn(Long userId);

    /**
     * 删除入住记录
     */
    R<String> delete(long id);

    /**
     * 获取房间已占用床位
     */
    R<java.util.List<Integer>> getOccupiedBeds(Long roomId);
}
