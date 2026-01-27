package com.coding.service;

import com.coding.entity.Building;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import java.util.List;

/**
 * <p>
 * 宿舍楼表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
public interface IBuildingService {

    /**
     * 分页查询
     */
    PageResult<Building> page(Integer status, Integer genderType, Long managerId, RequestPage param);

    /**
     * 获取全部列表（用于下拉选择）
     */
    R<List<Building>> list(Long managerId);

    /**
     * 新增
     */
    R<String> add(Building building);

    /**
     * 更新
     */
    R<String> update(Building building);

    /**
     * 删除
     */
    R<String> delete(long id);

    /**
     * 根据主键 id 查询
     */
    R<Building> findById(long id);
}
