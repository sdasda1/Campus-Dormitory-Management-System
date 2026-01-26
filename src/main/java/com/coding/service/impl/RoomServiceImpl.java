package com.coding.service.impl;

import com.coding.entity.Room;
import com.coding.mapper.RoomMapper;
import com.coding.service.IRoomService;
import com.coding.mybatis.utils.DomainUtil;
import com.coding.utils.R;
import org.springframework.stereotype.Service;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.coding.utils.RequestPage;
import com.coding.utils.PageResult;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 房间表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@AllArgsConstructor
@Service
public class RoomServiceImpl implements IRoomService {

    private final RoomMapper roomMapper;

    @Override
    public PageResult<Room> page(Long buildingId, Integer floor, Integer status, RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(Room.class) + " desc");

        Room query = new Room();
        if (buildingId != null) {
            query.setBuildingId(buildingId);
        }
        if (floor != null) {
            query.setFloor(floor);
        }
        if (status != null) {
            query.setStatus(status);
        }
        query.setDeleted(0);

        List<Room> list = roomMapper.select(query);
        PageInfo<Room> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<List<Room>> list(Long buildingId) {
        Room query = new Room();
        query.setDeleted(0);
        if (buildingId != null) {
            query.setBuildingId(buildingId);
        }
        List<Room> list = roomMapper.select(query);
        return R.createBySuccess(list);
    }

    @Override
    public R<List<Room>> available(Long buildingId) {
        Room query = new Room();
        query.setDeleted(0);
        if (buildingId != null) {
            query.setBuildingId(buildingId);
        }
        List<Room> list = roomMapper.select(query);
        // 过滤出有剩余床位的房间（status=1 可入住 且 当前人数 < 床位数）
        list = list.stream()
            .filter(room -> room.getStatus() != null && room.getStatus() == 1)
            .filter(room -> {
                int currentCount = room.getCurrentCount() != null ? room.getCurrentCount() : 0;
                int bedCount = room.getBedCount() != null ? room.getBedCount() : 0;
                return currentCount < bedCount;
            })
            .collect(java.util.stream.Collectors.toList());
        return R.createBySuccess(list);
    }

    @Override
    public R<String> add(Room room) {
        if (room == null) {
            return R.createByErrorMessage("添加失败");
        }
        room.setCreateTime(LocalDateTime.now());
        room.setDeleted(0);
        room.setCurrentCount(0);
        int resultCount = roomMapper.insertSelective(room);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> delete(long id) {
        Room room = roomMapper.selectByPrimaryKey(id);
        if (room == null) {
            return R.createByErrorMessage("房间不存在");
        }
        if (room.getCurrentCount() != null && room.getCurrentCount() > 0) {
            return R.createByErrorMessage("房间内有学生入住，无法删除");
        }
        room.setDeleted(1);
        room.setUpdateTime(LocalDateTime.now());
        int resultCount = roomMapper.updateByPrimaryKeySelective(room);
        if (resultCount == 0) {
            return R.createByErrorMessage("删除失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> update(Room room) {
        if (room.getRoomId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        Room record = roomMapper.selectByPrimaryKey(room.getRoomId());
        if (record == null) {
            return R.createByErrorMessage("更新失败，请检查");
        }
        room.setUpdateTime(LocalDateTime.now());
        int resultCount = roomMapper.updateByPrimaryKeySelective(room);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<Room> findById(long id) {
        Room room = roomMapper.selectByPrimaryKey(id);
        if (room == null) {
            return R.createByErrorMessage("查找失败");
        }
        return R.createBySuccess(room);
    }
}
