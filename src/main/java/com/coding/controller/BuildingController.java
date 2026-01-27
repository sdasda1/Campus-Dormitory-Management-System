package com.coding.controller;

import com.coding.entity.Building;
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
import com.coding.service.IBuildingService;
import io.swagger.annotations.ApiParam;
import javax.validation.Valid;
import java.util.List;

/**
 * <p>
 * 宿舍楼表 前端控制器
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Slf4j
@Api(tags = "宿舍楼管理")
@RequestMapping(Const.ADMIN + "building")
@RequiredArgsConstructor
@RestController
public class BuildingController {

    private final IBuildingService buildingService;

    @ApiOperation("分页查询")
    @GetMapping("page")
    public PageResult<Building> page(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer genderType,
            @RequestParam(required = false) Long managerId,
            @Validated RequestPage param) {
        return buildingService.page(status, genderType, managerId, param);
    }

    @ApiOperation("获取全部列表")
    @GetMapping("list")
    public R<List<Building>> list(@RequestParam(required = false) Long managerId) {
        return buildingService.list(managerId);
    }

    @ApiOperation("新增")
    @PostMapping("add")
    public R<String> add(@RequestBody @Validated Building building) {
        return buildingService.add(building);
    }

    @ApiOperation("删除")
    @GetMapping("delete")
    public R<String> delete(@RequestParam long id) {
        return buildingService.delete(id);
    }

    @ApiOperation("更新")
    @PostMapping("update")
    public R<String> update(@RequestBody @Valid Building building) {
        if (building.getBuildingId() == null) {
            return R.createByErrorMessage("传参有误，请检查");
        }
        return buildingService.update(building);
    }

    @ApiOperation("查询详情")
    @GetMapping("detail")
    public R<Building> findById(@ApiParam(name = "id", value = "主键id", required = true) @RequestParam long id) {
        return buildingService.findById(id);
    }
}
