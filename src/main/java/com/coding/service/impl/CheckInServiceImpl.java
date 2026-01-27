package com.coding.service.impl;

import com.coding.entity.CheckIn;
import com.coding.entity.Room;
import com.coding.mapper.CheckInMapper;
import com.coding.mapper.RoomMapper;
import com.coding.service.ICheckInService;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 入住记录表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@AllArgsConstructor
@Service
public class CheckInServiceImpl implements ICheckInService {

    private final CheckInMapper checkInMapper;
    private final RoomMapper roomMapper;

    @Override
    public PageResult<CheckIn> page(Long buildingId, Long roomId, Integer status, RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(CheckIn.class) + " desc");

        CheckIn query = new CheckIn();
        if (buildingId != null) {
            query.setBuildingId(buildingId);
        }
        if (roomId != null) {
            query.setRoomId(roomId);
        }
        if (status != null) {
            query.setStatus(status);
        }
        query.setDeleted(0);

        List<CheckIn> list = checkInMapper.select(query);
        PageInfo<CheckIn> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<String> add(CheckIn checkIn) {
        if (checkIn == null) {
            return R.createByErrorMessage("添加失败");
        }

        // 检查学生是否已有在住记录
        CheckIn existQuery = new CheckIn();
        existQuery.setUserId(checkIn.getUserId());
        existQuery.setStatus(1); // 在住状态
        existQuery.setDeleted(0);
        List<CheckIn> existList = checkInMapper.select(existQuery);
        if (!existList.isEmpty()) {
            return R.createByErrorMessage("该学生已有入住记录");
        }

        // 检查房间是否有空余床位
        Room room = roomMapper.selectByPrimaryKey(checkIn.getRoomId());
        if (room == null) {
            return R.createByErrorMessage("房间不存在");
        }
        if (room.getCurrentCount() >= room.getBedCount()) {
            return R.createByErrorMessage("房间已满，无法入住");
        }

        // 检查床位是否已被占用
        CheckIn bedQuery = new CheckIn();
        bedQuery.setRoomId(checkIn.getRoomId());
        bedQuery.setBedNumber(checkIn.getBedNumber());
        bedQuery.setStatus(1); // 在住状态
        bedQuery.setDeleted(0);
        List<CheckIn> bedList = checkInMapper.select(bedQuery);
        if (!bedList.isEmpty()) {
            return R.createByErrorMessage("该床位已被占用，请选择其他床位");
        }

        // 创建入住记录
        checkIn.setCreateTime(LocalDateTime.now());
        checkIn.setDeleted(0);
        checkIn.setStatus(1); // 在住
        int resultCount = checkInMapper.insertSelective(checkIn);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }

        // 更新房间入住人数
        room.setCurrentCount(room.getCurrentCount() + 1);
        if (room.getCurrentCount().equals(room.getBedCount())) {
            room.setStatus(2); // 已满
        }
        room.setUpdateTime(LocalDateTime.now());
        roomMapper.updateByPrimaryKeySelective(room);

        return R.createBySuccess();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public R<String> checkout(Long checkInId) {
        CheckIn checkIn = checkInMapper.selectByPrimaryKey(checkInId);
        if (checkIn == null) {
            return R.createByErrorMessage("入住记录不存在");
        }
        if (checkIn.getStatus() != 1) {
            return R.createByErrorMessage("该学生不在住");
        }

        // 更新入住记录
        checkIn.setStatus(2); // 已退宿
        checkIn.setActualCheckoutDate(LocalDate.now());
        checkIn.setUpdateTime(LocalDateTime.now());
        checkInMapper.updateByPrimaryKeySelective(checkIn);

        // 更新房间入住人数
        Room room = roomMapper.selectByPrimaryKey(checkIn.getRoomId());
        if (room != null) {
            room.setCurrentCount(Math.max(0, room.getCurrentCount() - 1));
            if (room.getStatus() == 2) {
                room.setStatus(1); // 改为可入住
            }
            room.setUpdateTime(LocalDateTime.now());
            roomMapper.updateByPrimaryKeySelective(room);
        }

        return R.createBySuccess();
    }

    @Override
    public R<CheckIn> findById(long id) {
        CheckIn checkIn = checkInMapper.selectByPrimaryKey(id);
        if (checkIn == null) {
            return R.createByErrorMessage("查找失败");
        }
        return R.createBySuccess(checkIn);
    }

    @Override
    public R<CheckIn> getMyCheckIn(Long userId) {
        CheckIn query = new CheckIn();
        query.setUserId(userId);
        query.setStatus(1); // 在住状态
        query.setDeleted(0);
        List<CheckIn> list = checkInMapper.select(query);
        if (list.isEmpty()) {
            return R.createByErrorMessage("暂无入住信息");
        }
        return R.createBySuccess(list.get(0));
    }

    @Override
    public R<String> delete(long id) {
        CheckIn checkIn = checkInMapper.selectByPrimaryKey(id);
        if (checkIn == null) {
            return R.createByErrorMessage("记录不存在");
        }
        checkIn.setDeleted(1);
        checkIn.setUpdateTime(LocalDateTime.now());
        checkInMapper.updateByPrimaryKeySelective(checkIn);
        return R.createBySuccess();
    }

    @Override
    public R<List<Integer>> getOccupiedBeds(Long roomId) {
        CheckIn query = new CheckIn();
        query.setRoomId(roomId);
        query.setStatus(1); // 在住状态
        query.setDeleted(0);
        List<CheckIn> list = checkInMapper.select(query);
        List<Integer> occupiedBeds = list.stream()
                .map(CheckIn::getBedNumber)
                .filter(bed -> bed != null)
                .collect(java.util.stream.Collectors.toList());
        return R.createBySuccess(occupiedBeds);
    }
}
