package com.coding.entity;

import java.io.Serializable;
import java.math.BigDecimal;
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
 * 房间表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "room")
@ApiModel(value = "Room对象", description = "房间表")
public class Room implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 房间ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    @ApiModelProperty(value = "房间ID")
    private Long roomId;

    /**
     * 所属宿舍楼ID
     */
    @Column(name = "building_id")
    @ApiModelProperty(value = "所属宿舍楼ID")
    private Long buildingId;

    /**
     * 房间编号
     */
    @Column(name = "room_code")
    @ApiModelProperty(value = "房间编号")
    private String roomCode;

    /**
     * 所在楼层
     */
    @Column(name = "floor")
    @ApiModelProperty(value = "所在楼层")
    private Integer floor;

    /**
     * 床位数
     */
    @Column(name = "bed_count")
    @ApiModelProperty(value = "床位数")
    private Integer bedCount;

    /**
     * 当前入住人数
     */
    @Column(name = "current_count")
    @ApiModelProperty(value = "当前入住人数")
    private Integer currentCount;

    /**
     * 房间类型：1-普通宿舍，2-研究生宿舍，3-留学生宿舍
     */
    @Column(name = "room_type")
    @ApiModelProperty(value = "房间类型：1-普通宿舍，2-研究生宿舍，3-留学生宿舍")
    private Integer roomType;

    /**
     * 是否有独立卫生间：1-有，0-无
     */
    @Column(name = "has_bathroom")
    @ApiModelProperty(value = "是否有独立卫生间：1-有，0-无")
    private Integer hasBathroom;

    /**
     * 是否有空调：1-有，0-无
     */
    @Column(name = "has_air_conditioner")
    @ApiModelProperty(value = "是否有空调：1-有，0-无")
    private Integer hasAirConditioner;

    /**
     * 住宿费用（每学年）
     */
    @Column(name = "price")
    @ApiModelProperty(value = "住宿费用（每学年）")
    private BigDecimal price;

    /**
     * 状态：1-可入住，2-已满，3-维修中，0-停用
     */
    @Column(name = "status")
    @ApiModelProperty(value = "状态：1-可入住，2-已满，3-维修中，0-停用")
    private Integer status;

    /**
     * 备注说明
     */
    @Column(name = "description")
    @ApiModelProperty(value = "备注说明")
    private String description;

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
