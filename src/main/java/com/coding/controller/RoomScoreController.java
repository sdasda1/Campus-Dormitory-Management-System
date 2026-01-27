package com.coding.controller;

import com.coding.entity.RoomScore;
import com.coding.utils.R;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import com.coding.common.Const;
import com.coding.utils.PageResult;
import com.coding.utils.RequestPage;
import io.swagger.annotations.ApiOperation;
import com.coding.service.IRoomScoreService;
import io.swagger.annotations.ApiParam;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 宿舍评分表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@Api(tags = "宿舍评分管理")
@RequestMapping(Const.ADMIN + "score")
@RequiredArgsConstructor
@RestController
public class RoomScoreController {

    private final IRoomScoreService roomScoreService;

    @ApiOperation("分页查询")
    @GetMapping("page")
    public PageResult<RoomScore> page(
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Long roomId,
            @Validated RequestPage param) {
        return roomScoreService.page(buildingId, roomId, param);
    }

    @ApiOperation("新增评分")
    @PostMapping("add")
    public R<String> add(@RequestBody @Validated RoomScore roomScore) {
        return roomScoreService.add(roomScore);
    }

    @ApiOperation("更新评分")
    @PostMapping("update")
    public R<String> update(@RequestBody @Valid RoomScore roomScore) {
        return roomScoreService.update(roomScore);
    }

    @ApiOperation("查询详情")
    @GetMapping("detail")
    public R<RoomScore> findById(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return roomScoreService.findById(id);
    }

    @ApiOperation("获取房间的评分历史")
    @GetMapping("room")
    public R<List<RoomScore>> getRoomScores(@RequestParam Long roomId) {
        return roomScoreService.getRoomScores(roomId);
    }

    @ApiOperation("获取评分排行榜")
    @GetMapping("ranking")
    public R<List<RoomScore>> ranking(
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        return roomScoreService.ranking(buildingId, limit);
    }

    @ApiOperation("删除评分记录")
    @GetMapping("delete")
    public R<String> delete(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return roomScoreService.delete(id);
    }
}
