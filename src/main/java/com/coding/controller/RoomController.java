package com.coding.controller;

import com.coding.entity.Room;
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
import com.coding.service.IRoomService;
import io.swagger.annotations.ApiParam;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 房间表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@Api(tags = "房间管理")
@RequestMapping(Const.ADMIN + "room")
@RequiredArgsConstructor
@RestController
public class RoomController {

    private final IRoomService roomService;

    @ApiOperation("分页查询")
    @GetMapping("page")
    public PageResult<Room> page(
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Integer floor,
            @RequestParam(required = false) Integer status,
            @Validated RequestPage param) {
        return roomService.page(buildingId, floor, status, param);
    }

    @ApiOperation("获取房间列表")
    @GetMapping("list")
    public R<List<Room>> list(@RequestParam(required = false) Long buildingId) {
        return roomService.list(buildingId);
    }

    @ApiOperation("获取可入住房间列表")
    @GetMapping("available")
    public R<List<Room>> available(@RequestParam(required = false) Long buildingId) {
        return roomService.available(buildingId);
    }

    @ApiOperation("新增")
    @PostMapping("add")
    public R<String> add(@RequestBody @Validated Room room) {
        return roomService.add(room);
    }

    @ApiOperation("删除")
    @GetMapping("delete")
    public R<String> delete(@RequestParam long id) {
        return roomService.delete(id);
    }

    @ApiOperation("更新")
    @PostMapping("update")
    public R<String> update(@RequestBody @Valid Room room) {
        if (room.getRoomId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        return roomService.update(room);
    }

    @ApiOperation("查询详情")
    @GetMapping("detail")
    public R<Room> findById(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return roomService.findById(id);
    }
}
