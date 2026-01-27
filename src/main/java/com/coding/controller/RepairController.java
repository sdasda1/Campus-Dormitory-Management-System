package com.coding.controller;

import com.coding.entity.Repair;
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
import com.coding.service.IRepairService;
import io.swagger.annotations.ApiParam;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 报修申请表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@Api(tags = "报修管理")
@RequestMapping(Const.ADMIN + "repair")
@RequiredArgsConstructor
@RestController
public class RepairController {

    private final IRepairService repairService;

    @ApiOperation("分页查询")
    @GetMapping("page")
    public PageResult<Repair> page(
            @RequestParam(required = false) Long buildingId,
            @RequestParam(required = false) Integer repairType,
            @RequestParam(required = false) Integer status,
            @Validated RequestPage param) {
        return repairService.page(buildingId, repairType, status, param);
    }

    @ApiOperation("提交报修申请")
    @PostMapping("add")
    public R<String> add(@RequestBody @Validated Repair repair) {
        return repairService.add(repair);
    }

    @ApiOperation("更新报修信息")
    @PostMapping("update")
    public R<String> update(@RequestBody @Valid Repair repair) {
        return repairService.update(repair);
    }

    @ApiOperation("处理报修申请")
    @PostMapping("handle")
    public R<String> handle(@RequestParam Long repairId, @RequestParam Long handlerId) {
        return repairService.handle(repairId, handlerId);
    }

    @ApiOperation("完成报修")
    @PostMapping("complete")
    public R<String> complete(@RequestParam Long repairId, @RequestParam(required = false) String handleResult) {
        return repairService.complete(repairId, handleResult);
    }

    @ApiOperation("取消报修申请")
    @GetMapping("cancel")
    public R<String> cancel(@RequestParam Long repairId) {
        return repairService.cancel(repairId);
    }

    @ApiOperation("查询详情")
    @GetMapping("detail")
    public R<Repair> findById(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return repairService.findById(id);
    }

    @ApiOperation("获取我的报修申请")
    @GetMapping("my")
    public R<List<Repair>> getMyRepairs(@RequestParam Long userId) {
        return repairService.getMyRepairs(userId);
    }

    @ApiOperation("评价报修服务")
    @PostMapping("rate")
    public R<String> rate(
            @RequestParam Long repairId,
            @RequestParam Integer rating,
            @RequestParam(required = false) String ratingComment) {
        return repairService.rate(repairId, rating, ratingComment);
    }

    @ApiOperation("删除报修记录")
    @GetMapping("delete")
    public R<String> delete(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return repairService.delete(id);
    }
}
