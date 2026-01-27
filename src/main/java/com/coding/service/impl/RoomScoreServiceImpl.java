package com.coding.service.impl;

import com.coding.entity.RoomScore;
import com.coding.mapper.RoomScoreMapper;
import com.coding.service.IRoomScoreService;
import com.coding.mybatis.utils.DomainUtil;
import com.coding.utils.R;
import org.springframework.stereotype.Service;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.coding.utils.RequestPage;
import com.coding.utils.PageResult;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 宿舍评分表 服务实现类
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@AllArgsConstructor
@Service
public class RoomScoreServiceImpl implements IRoomScoreService {

    private final RoomScoreMapper roomScoreMapper;

    @Override
    public PageResult<RoomScore> page(Long buildingId, Long roomId, RequestPage param) {
        PageHelper.startPage(param.getPage(), param.getSize(), DomainUtil.getKeyName(RoomScore.class) + " desc");

        RoomScore query = new RoomScore();
        if (buildingId != null) {
            query.setBuildingId(buildingId);
        }
        if (roomId != null) {
            query.setRoomId(roomId);
        }
        query.setDeleted(0);

        List<RoomScore> list = roomScoreMapper.select(query);
        PageInfo<RoomScore> pageInfo = new PageInfo<>(list);
        return PageResult.success(pageInfo.getTotal(), pageInfo.getList());
    }

    @Override
    public R<String> add(RoomScore roomScore) {
        if (roomScore == null) {
            return R.createByErrorMessage("添加失败");
        }

        // 检查当天是否已有评分记录
        RoomScore existQuery = new RoomScore();
        existQuery.setRoomId(roomScore.getRoomId());
        existQuery.setCheckDate(roomScore.getCheckDate() != null ? roomScore.getCheckDate() : LocalDate.now());
        existQuery.setDeleted(0);
        List<RoomScore> existList = roomScoreMapper.select(existQuery);
        if (!existList.isEmpty()) {
            return R.createByErrorMessage("该房间当天已有评分记录");
        }

        // 计算总分和等级
        calculateScoreAndGrade(roomScore);

        roomScore.setCreateTime(LocalDateTime.now());
        roomScore.setDeleted(0);
        if (roomScore.getCheckDate() == null) {
            roomScore.setCheckDate(LocalDate.now());
        }
        int resultCount = roomScoreMapper.insertSelective(roomScore);
        if (resultCount == 0) {
            return R.createByErrorMessage("添加失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<String> update(RoomScore roomScore) {
        if (roomScore.getScoreId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        RoomScore record = roomScoreMapper.selectByPrimaryKey(roomScore.getScoreId());
        if (record == null) {
            return R.createByErrorMessage("更新失败，请检查");
        }

        // 只能修改当天的记录
        if (!record.getCheckDate().equals(LocalDate.now())) {
            return R.createByErrorMessage("只能修改当天的评分记录");
        }

        // 重新计算总分和等级
        calculateScoreAndGrade(roomScore);

        roomScore.setUpdateTime(LocalDateTime.now());
        int resultCount = roomScoreMapper.updateByPrimaryKeySelective(roomScore);
        if (resultCount == 0) {
            return R.createByErrorMessage("更新失败");
        }
        return R.createBySuccess();
    }

    @Override
    public R<RoomScore> findById(long id) {
        RoomScore roomScore = roomScoreMapper.selectByPrimaryKey(id);
        if (roomScore == null) {
            return R.createByErrorMessage("查找失败");
        }
        return R.createBySuccess(roomScore);
    }

    @Override
    public R<List<RoomScore>> getRoomScores(Long roomId) {
        RoomScore query = new RoomScore();
        query.setRoomId(roomId);
        query.setDeleted(0);
        List<RoomScore> list = roomScoreMapper.select(query);
        return R.createBySuccess(list);
    }

    @Override
    public R<List<RoomScore>> ranking(Long buildingId, Integer limit) {
        PageHelper.startPage(1, limit != null ? limit : 10, "total_score desc");

        RoomScore query = new RoomScore();
        if (buildingId != null) {
            query.setBuildingId(buildingId);
        }
        query.setDeleted(0);

        List<RoomScore> list = roomScoreMapper.select(query);
        return R.createBySuccess(list);
    }

    /**
     * 计算总分和等级
     */
    private void calculateScoreAndGrade(RoomScore roomScore) {
        int hygiene = roomScore.getHygieneScore() != null ? roomScore.getHygieneScore() : 0;
        int safety = roomScore.getSafetyScore() != null ? roomScore.getSafetyScore() : 0;
        int discipline = roomScore.getDisciplineScore() != null ? roomScore.getDisciplineScore() : 0;

        int totalScore = (hygiene + safety + discipline) / 3;
        roomScore.setTotalScore(totalScore);

        // 计算等级
        String grade;
        if (totalScore >= 90) {
            grade = "A";
        } else if (totalScore >= 80) {
            grade = "B";
        } else if (totalScore >= 60) {
            grade = "C";
        } else {
            grade = "D";
        }
        roomScore.setGrade(grade);
    }

    @Override
    public R<String> delete(long id) {
        RoomScore roomScore = roomScoreMapper.selectByPrimaryKey(id);
        if (roomScore == null) {
            return R.createByErrorMessage("记录不存在");
        }
        roomScore.setDeleted(1);
        roomScore.setUpdateTime(LocalDateTime.now());
        roomScoreMapper.updateByPrimaryKeySelective(roomScore);
        return R.createBySuccess();
    }
}
