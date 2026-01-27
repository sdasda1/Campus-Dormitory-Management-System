package com.coding.service;

import com.coding.entity.RoomChange;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import java.util.List;

/**
 * <p>
 * 换宿申请表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
public interface IRoomChangeService {

    /**
     * 分页查询
     */
    PageResult<RoomChange> page(Integer status, RequestPage param);

    /**
     * 提交换宿申请
     */
    R<String> apply(RoomChange roomChange);

    /**
     * 审核换宿申请
     */
    R<String> review(Long changeId, Integer status, Long reviewerId, String reviewRemark);

    /**
     * 获取我的换宿申请
     */
    R<List<RoomChange>> getMyApplications(Long userId);

    /**
     * 删除换宿申请
     */
    R<String> delete(long id);
}
