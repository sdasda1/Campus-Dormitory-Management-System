package com.coding.controller;

import com.coding.entity.CheckIn;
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
import com.coding.service.ICheckInService;
import io.swagger.annotations.ApiParam;

/**
 * <p>
 * 入住记录表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@Api(tags = "入住管理")
@RequestMapping(Const.ADMIN + "checkin")
@RequiredArgsConstructor
@RestController
public class CheckInController {

    private final ICheckInService checkInService;

    @ApiOperation("分页查询")
    @GetMapping("page")
    public PageResult<CheckIn> page(
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) Integer status,
            @Validated RequestPage param) {
        return checkInService.page(buildingId, roomId, status, param);
    }

    @ApiOperation("学生入住登记")
    @PostMapping("add")
    public R<String> add(@RequestBody @Validated CheckIn checkIn) {
        return checkInService.add(checkIn);
    }

    @ApiOperation("学生退宿")
    @PostMapping("checkout")
    public R<String> checkout(@RequestParam Long checkInId) {
        return checkInService.checkout(checkInId);
    }

    @ApiOperation("查询详情")
    @GetMapping("detail")
    public R<CheckIn> findById(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return checkInService.findById(id);
    }

    @ApiOperation("获取当前学生的入住信息")
    @GetMapping("my")
    public R<CheckIn> getMyCheckIn(@RequestParam Long userId) {
        return checkInService.getMyCheckIn(userId);
    }

    @ApiOperation("删除入住记录")
    @GetMapping("delete")
    public R<String> delete(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return checkInService.delete(id);
    }

    @ApiOperation("获取房间已占用床位")
    @GetMapping("occupiedBeds")
    public R<java.util.List<Integer>> getOccupiedBeds(@RequestParam Long roomId) {
        return checkInService.getOccupiedBeds(roomId);
    }
}
