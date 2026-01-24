package com.coding.service;

import com.coding.entity.Room;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import java.util.List;

/**
 * <p>
 * 房间表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
public interface IRoomService {

    /**
     * 分页查询
     */
    PageResult<Room> page(Long buildingId, Integer floor, Integer status, RequestPage param);

    /**
     * 获取房间列表（按宿舍楼筛选）
     */
    R<List<Room>> list(Long buildingId);

    /**
     * 获取可入住房间列表
     */
    R<List<Room>> available(Long buildingId);

    /**
     * 新增
     */
    R<String> add(Room room);

    /**
     * 更新
     */
    R<String> update(Room room);

    /**
     * 删除
     */
    R<String> delete(long id);

    /**
     * 根据主键 id 查询
     */
    R<Room> findById(long id);
}
