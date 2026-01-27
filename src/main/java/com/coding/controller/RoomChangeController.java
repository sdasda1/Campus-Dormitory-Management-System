package com.coding.controller;

import com.coding.entity.RoomChange;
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
import com.coding.service.IRoomChangeService;
import java.util.List;

/**
 * <p>
 * 换宿申请表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@Api(tags = "换宿申请管理")
@RequestMapping(Const.ADMIN + "roomchange")
@RequiredArgsConstructor
@RestController
public class RoomChangeController {

    private final IRoomChangeService roomChangeService;

    @ApiOperation("分页查询")
    @GetMapping("page")
    public PageResult<RoomChange> page(
            @RequestParam(required = false) Integer status,
            @Validated RequestPage param) {
        return roomChangeService.page(status, param);
    }

    @ApiOperation("提交换宿申请")
    @PostMapping("apply")
    public R<String> apply(@RequestBody @Validated RoomChange roomChange) {
        return roomChangeService.apply(roomChange);
    }

    @ApiOperation("审核换宿申请")
    @PostMapping("review")
    public R<String> review(
            @RequestParam Long changeId,
            @RequestParam Integer status,
            @RequestParam Long reviewerId,
            @RequestParam(required = false) String reviewRemark) {
        return roomChangeService.review(changeId, status, reviewerId, reviewRemark);
    }

    @ApiOperation("获取我的换宿申请")
    @GetMapping("my")
    public R<List<RoomChange>> getMyApplications(@RequestParam Long userId) {
        return roomChangeService.getMyApplications(userId);
    }

    @ApiOperation("删除换宿申请")
    @GetMapping("delete")
    public R<String> delete(@RequestParam long id) {
        return roomChangeService.delete(id);
    }
}
