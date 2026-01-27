package com.coding.service.impl;

import com.coding.entity.Repair;
import com.coding.mapper.RepairMapper;
import com.coding.service.IRepairService;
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
 * 报修申请表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@AllArgsConstructor
@Service
public class RepairServiceImpl implements IRepairService {

    private final RepairMapper repairMapper;

    @Override
    public PageResult<Repair> page(Long buildingId, Integer repairType, Integer status, RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(Repair.class) + " desc");

        Repair query = new Repair();
        if (buildingId != null) {
            query.setBuildingId(buildingId);
        }
        if (repairType != null) {
            query.setRepairType(repairType);
        }
        if (status != null) {
            query.setStatus(status);
        }
        query.setDeleted(0);

        List<Repair> list = repairMapper.select(query);
        PageInfo<Repair> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<String> add(Repair repair) {
        if (repair == null) {
            return R.createByErrorMessage("添加失败");
        }
        repair.setCreateTime(LocalDateTime.now());
        repair.setDeleted(0);
        repair.setStatus(0); // 待处理
        int resultCount = repairMapper.insertSelective(repair);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> update(Repair repair) {
        if (repair.getRepairId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        Repair record = repairMapper.selectByPrimaryKey(repair.getRepairId());
        if (record == null) {
            return R.createByErrorMessage("更新失败，请检查");
        }
        repair.setUpdateTime(LocalDateTime.now());
        int resultCount = repairMapper.updateByPrimaryKeySelective(repair);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> handle(Long repairId, Long handlerId) {
        Repair repair = repairMapper.selectByPrimaryKey(repairId);
        if (repair == null) {
            return R.createByErrorMessage("报修记录不存在");
        }
        if (repair.getStatus() != 0) {
            return R.createByErrorMessage("该报修已在处理中或已完成");
        }
        repair.setStatus(1); // 处理中
        repair.setHandlerId(handlerId);
        repair.setHandleTime(LocalDateTime.now());
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.updateByPrimaryKeySelective(repair);
        return R.createBySuccess();
    }

    @Override
    public R<String> complete(Long repairId, String handleResult) {
        Repair repair = repairMapper.selectByPrimaryKey(repairId);
        if (repair == null) {
            return R.createByErrorMessage("报修记录不存在");
        }
        if (repair.getStatus() != 1) {
            return R.createByErrorMessage("只有处理中的报修才能完成");
        }
        repair.setStatus(2); // 已完成
        repair.setHandleResult(handleResult);
        repair.setCompleteTime(LocalDateTime.now());
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.updateByPrimaryKeySelective(repair);
        return R.createBySuccess();
    }

    @Override
    public R<String> cancel(Long repairId) {
        Repair repair = repairMapper.selectByPrimaryKey(repairId);
        if (repair == null) {
            return R.createByErrorMessage("报修记录不存在");
        }
        if (repair.getStatus() != 0) {
            return R.createByErrorMessage("只有待处理的报修才能取消");
        }
        repair.setStatus(3); // 已取消
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.updateByPrimaryKeySelective(repair);
        return R.createBySuccess();
    }

    @Override
    public R<Repair> findById(long id) {
        Repair repair = repairMapper.selectByPrimaryKey(id);
        if (repair == null) {
            return R.createByErrorMessage("查找失败");
        }
        return R.createBySuccess(repair);
    }

    @Override
    public R<List<Repair>> getMyRepairs(Long userId) {
        Repair query = new Repair();
        query.setUserId(userId);
        query.setDeleted(0);
        List<Repair> list = repairMapper.select(query);
        return R.createBySuccess(list);
    }

    @Override
    public R<String> rate(Long repairId, Integer rating, String ratingComment) {
        Repair repair = repairMapper.selectByPrimaryKey(repairId);
        if (repair == null) {
            return R.createByErrorMessage("报修记录不存在");
        }
        if (repair.getStatus() != 2) {
            return R.createByErrorMessage("只有已完成的报修才能评价");
        }
        repair.setRating(rating);
        repair.setRatingComment(ratingComment);
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.updateByPrimaryKeySelective(repair);
        return R.createBySuccess();
    }

    @Override
    public R<String> delete(long id) {
        Repair repair = repairMapper.selectByPrimaryKey(id);
        if (repair == null) {
            return R.createByErrorMessage("记录不存在");
        }
        repair.setDeleted(1);
        repair.setUpdateTime(LocalDateTime.now());
        repairMapper.updateByPrimaryKeySelective(repair);
        return R.createBySuccess();
    }
}
