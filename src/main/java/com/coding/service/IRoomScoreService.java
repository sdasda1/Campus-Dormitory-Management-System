package com.coding.service;

import com.coding.entity.RoomScore;
import com.coding.utils.R;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import java.util.List;

/**
 * <p>
 * 宿舍评分表 服务类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
public interface IRoomScoreService {

    /**
     * 分页查询
     */
    PageResult<RoomScore> page(Long buildingId, Long roomId, RequestPage param);

    /**
     * 新增评分
     */
    R<String> add(RoomScore roomScore);

    /**
     * 更新评分
     */
    R<String> update(RoomScore roomScore);

    /**
     * 根据主键 id 查询
     */
    R<RoomScore> findById(long id);

    /**
     * 获取房间的评分历史
     */
    R<List<RoomScore>> getRoomScores(Long roomId);

    /**
     * 获取评分排行榜
     */
    R<List<RoomScore>> ranking(Long buildingId, Integer limit);

    /**
     * 删除评分记录
     */
    R<String> delete(long id);
}
