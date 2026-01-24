package com.coding.entity;

import java.io.Serializable;
import java.time.LocalDate;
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
 * 入住记录表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "check_in")
@ApiModel(value = "CheckIn对象", description = "入住记录表")
public class CheckIn implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 入住记录ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "check_in_id")
    @ApiModelProperty(value = "入住记录ID")
    private Long checkInId;

    /**
     * 学生ID
     */
    @Column(name = "user_id")
    @ApiModelProperty(value = "学生ID")
    private Long userId;

    /**
     * 宿舍楼ID
     */
    @Column(name = "building_id")
    @ApiModelProperty(value = "宿舍楼ID")
    private Long buildingId;

    /**
     * 房间ID
     */
    @Column(name = "room_id")
    @ApiModelProperty(value = "房间ID")
    private Long roomId;

    /**
     * 床位号
     */
    @Column(name = "bed_number")
    @ApiModelProperty(value = "床位号")
    private Integer bedNumber;

    /**
     * 入住日期
     */
    @Column(name = "check_in_date")
    @ApiModelProperty(value = "入住日期")
    private LocalDate checkInDate;

    /**
     * 预计退宿日期
     */
    @Column(name = "expected_checkout_date")
    @ApiModelProperty(value = "预计退宿日期")
    private LocalDate expectedCheckoutDate;

    /**
     * 实际退宿日期
     */
    @Column(name = "actual_checkout_date")
    @ApiModelProperty(value = "实际退宿日期")
    private LocalDate actualCheckoutDate;

    /**
     * 状态：1-在住，2-已退宿，3-换宿中
     */
    @Column(name = "status")
    @ApiModelProperty(value = "状态：1-在住，2-已退宿，3-换宿中")
    private Integer status;

    /**
     * 学年
     */
    @Column(name = "academic_year")
    @ApiModelProperty(value = "学年")
    private String academicYear;

    /**
     * 学期：1-第一学期，2-第二学期
     */
    @Column(name = "semester")
    @ApiModelProperty(value = "学期：1-第一学期，2-第二学期")
    private Integer semester;

    /**
     * 备注
     */
    @Column(name = "remark")
    @ApiModelProperty(value = "备注")
    private String remark;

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
