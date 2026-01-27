package com.coding.service.impl;

import com.coding.entity.Building;
import com.coding.mapper.BuildingMapper;
import com.coding.service.IBuildingService;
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
 * 宿舍楼表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@AllArgsConstructor
@Service
public class BuildingServiceImpl implements IBuildingService {

    private final BuildingMapper buildingMapper;

    @Override
    public PageResult<Building> page(Integer status, Integer genderType, Long managerId, RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(Building.class) + " desc");

        Building query = new Building();
        if (status != null) {
            query.setStatus(status);
        }
        if (genderType != null) {
            query.setGenderType(genderType);
        }
        if (managerId != null) {
            query.setManagerId(managerId);
        }
        query.setDeleted(0);

        List<Building> list = buildingMapper.select(query);
        PageInfo<Building> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<List<Building>> list(Long managerId) {
        Building query = new Building();
        query.setDeleted(0);
        query.setStatus(1);
        if (managerId != null) {
            query.setManagerId(managerId);
        }
        List<Building> list = buildingMapper.select(query);
        return R.createBySuccess(list);
    }

    @Override
    public R<String> add(Building building) {
        if (building == null) {
            return R.createByErrorMessage("添加失败");
        }
        building.setCreateTime(LocalDateTime.now());
        building.setDeleted(0);
        int resultCount = buildingMapper.insertSelective(building);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> delete(long id) {
        Building building = buildingMapper.selectByPrimaryKey(id);
        if (building == null) {
            return R.createByErrorMessage("宿舍楼不存在");
        }
        building.setDeleted(1);
        building.setUpdateTime(LocalDateTime.now());
        int resultCount = buildingMapper.updateByPrimaryKeySelective(building);
        if (resultCount == 0) {
            return R.createByErrorMessage("删除失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> update(Building building) {
        if (building.getBuildingId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        Building record = buildingMapper.selectByPrimaryKey(building.getBuildingId());
        if (record == null) {
            return R.createByErrorMessage("更新失败，请检查");
        }
        building.setUpdateTime(LocalDateTime.now());
        int resultCount = buildingMapper.updateByPrimaryKeySelective(building);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<Building> findById(long id) {
        Building building = buildingMapper.selectByPrimaryKey(id);
        if (building == null) {
            return R.createByErrorMessage("查找失败");
        }
        return R.createBySuccess(building);
    }
}
