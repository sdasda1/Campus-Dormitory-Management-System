package com.coding.service.impl;

import com.coding.entity.RoomChange;
import com.coding.entity.CheckIn;
import com.coding.entity.Room;
import com.coding.mapper.RoomChangeMapper;
import com.coding.mapper.CheckInMapper;
import com.coding.mapper.RoomMapper;
import com.coding.service.IRoomChangeService;
import com.coding.mybatis.utils.DomainUtil;
import com.coding.utils.R;
import org.springframework.stereotype.Service;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.coding.utils.RequestPage;
import com.coding.utils.PageResult;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 换宿申请表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@AllArgsConstructor
@Service
public class RoomChangeServiceImpl implements IRoomChangeService {

    private final RoomChangeMapper roomChangeMapper;
    private final CheckInMapper checkInMapper;
    private final RoomMapper roomMapper;

    @Override
    public PageResult<RoomChange> page(Integer status, RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(RoomChange.class) + " desc");

        RoomChange query = new RoomChange();
        if (status != null) {
            query.setStatus(status);
        }
        query.setDeleted(0);

        List<RoomChange> list = roomChangeMapper.select(query);
        PageInfo<RoomChange> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<String> apply(RoomChange roomChange) {
        if (roomChange == null) {
            return R.createByErrorMessage("申请失败");
        }

        // 检查目标房间是否有空位
        Room newRoom = roomMapper.selectByPrimaryKey(roomChange.getNewRoomId());
        if (newRoom == null) {
            return R.createByErrorMessage("目标房间不存在");
        }
        if (newRoom.getCurrentCount() >= newRoom.getBedCount()) {
            return R.createByErrorMessage("目标房间已满");
        }

        roomChange.setCreateTime(LocalDateTime.now());
        roomChange.setDeleted(0);
        roomChange.setStatus(0); // 待审核
        int resultCount = roomChangeMapper.insertSelective(roomChange);
        if (resultCount == 0) {
            return R.createByErrorMessage("申请失败");
        }
        return R.createBySuccess();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<String> review(Long changeId, Integer status, Long reviewerId, String reviewRemark) {
        RoomChange roomChange = roomChangeMapper.selectByPrimaryKey(changeId);
        if (roomChange == null) {
            return R.createByErrorMessage("申请记录不存在");
        }
        if (roomChange.getStatus() != 0) {
            return R.createByErrorMessage("该申请已处理");
        }

        roomChange.setStatus(status);
        roomChange.setReviewerId(reviewerId);
        roomChange.setReviewTime(LocalDateTime.now());
        roomChange.setReviewRemark(reviewRemark);
        roomChange.setUpdateTime(LocalDateTime.now());

        // 如果审核通过，执行换宿操作
        if (status == 1) {
            // 更新原房间人数
            Room oldRoom = roomMapper.selectByPrimaryKey(roomChange.getOldRoomId());
            if (oldRoom != null) {
                oldRoom.setCurrentCount(Math.max(0, oldRoom.getCurrentCount() - 1));
                if (oldRoom.getStatus() == 2) {
                    oldRoom.setStatus(1);
                }
                oldRoom.setUpdateTime(LocalDateTime.now());
                roomMapper.updateByPrimaryKeySelective(oldRoom);
            }

            // 更新目标房间人数
            Room newRoom = roomMapper.selectByPrimaryKey(roomChange.getNewRoomId());
            if (newRoom != null) {
                newRoom.setCurrentCount(newRoom.getCurrentCount() + 1);
                if (newRoom.getCurrentCount().equals(newRoom.getBedCount())) {
                    newRoom.setStatus(2);
                }
                newRoom.setUpdateTime(LocalDateTime.now());
                roomMapper.updateByPrimaryKeySelective(newRoom);
            }

            // 更新入住记录
            CheckIn query = new CheckIn();
            query.setUserId(roomChange.getUserId());
            query.setStatus(1);
            query.setDeleted(0);
            List<CheckIn> checkInList = checkInMapper.select(query);
            if (!checkInList.isEmpty()) {
                CheckIn checkIn = checkInList.get(0);
                checkIn.setRoomId(roomChange.getNewRoomId());
                checkIn.setBuildingId(newRoom != null ? newRoom.getBuildingId() : checkIn.getBuildingId());
                checkIn.setUpdateTime(LocalDateTime.now());
                checkInMapper.updateByPrimaryKeySelective(checkIn);
            }

            roomChange.setStatus(3); // 已完成
        }

        roomChangeMapper.updateByPrimaryKeySelective(roomChange);
        return R.createBySuccess();
    }

    @Override
    public R<List<RoomChange>> getMyApplications(Long userId) {
        RoomChange query = new RoomChange();
        query.setUserId(userId);
        query.setDeleted(0);
        List<RoomChange> list = roomChangeMapper.select(query);
        return R.createBySuccess(list);
    }

    @Override
    public R<String> delete(long id) {
        RoomChange roomChange = roomChangeMapper.selectByPrimaryKey(id);
        if (roomChange == null) {
            return R.createByErrorMessage("记录不存在");
        }
        roomChange.setDeleted(1);
        roomChange.setUpdateTime(LocalDateTime.now());
        roomChangeMapper.updateByPrimaryKeySelective(roomChange);
        return R.createBySuccess();
    }
}
