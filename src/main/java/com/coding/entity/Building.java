package com.coding.entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 宿舍楼表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "building")
@ApiModel(value = "Building对象", description = "宿舍楼表")
public class Building implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 宿舍楼ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "building_id")
    @ApiModelProperty(value = "宿舍楼ID")
    private Long buildingId;

    /**
     * 宿舍楼名称
     */
    @Column(name = "building_name")
    @ApiModelProperty(value = "宿舍楼名称")
    private String buildingName;

    /**
     * 宿舍楼编码
     */
    @Column(name = "building_code")
    @ApiModelProperty(value = "宿舍楼编码")
    private String buildingCode;

    /**
     * 总楼层数
     */
    @Column(name = "total_floors")
    @ApiModelProperty(value = "总楼层数")
    private Integer totalFloors;

    /**
     * 总房间数
     */
    @Column(name = "total_rooms")
    @ApiModelProperty(value = "总房间数")
    private Integer totalRooms;

    /**
     * 性别类型：1-男生宿舍，2-女生宿舍，3-混合
     */
    @Column(name = "gender_type")
    @ApiModelProperty(value = "性别类型：1-男生宿舍，2-女生宿舍，3-混合")
    private Integer genderType;

    /**
     * 宿管员ID
     */
    @Column(name = "manager_id")
    @ApiModelProperty(value = "宿管员ID")
    private Long managerId;

    /**
     * 宿舍楼地址
     */
    @Column(name = "address")
    @ApiModelProperty(value = "宿舍楼地址")
    private String address;

    /**
     * 备注说明
     */
    @Column(name = "description")
    @ApiModelProperty(value = "备注说明")
    private String description;

    /**
     * 状态：1-正常使用，0-停用
     */
    @Column(name = "status")
    @ApiModelProperty(value = "状态：1-正常使用，0-停用")
    private Integer status;

    /**
     * 创建时间
     */
    @Column(name = "create_time")
    @ApiModelProperty(value = "创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Column(name = "update_time")
    @ApiModelProperty(value = "更新时间")
    private LocalDateTime updateTime;

    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @Column(name = "deleted")
    @ApiModelProperty(value = "逻辑删除：0-未删除，1-已删除")
    private Integer deleted;
}
