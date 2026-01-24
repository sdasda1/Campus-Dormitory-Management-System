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
 * 换宿申请表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "room_change")
@ApiModel(value = "RoomChange对象", description = "换宿申请表")
public class RoomChange implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 换宿申请ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "change_id")
    @ApiModelProperty(value = "换宿申请ID")
    private Long changeId;

    /**
     * 申请学生ID
     */
    @Column(name = "user_id")
    @ApiModelProperty(value = "申请学生ID")
    private Long userId;

    /**
     * 原房间ID
     */
    @Column(name = "old_room_id")
    @ApiModelProperty(value = "原房间ID")
    private Long oldRoomId;

    /**
     * 目标房间ID
     */
    @Column(name = "new_room_id")
    @ApiModelProperty(value = "目标房间ID")
    private Long newRoomId;

    /**
     * 换宿原因
     */
    @Column(name = "reason")
    @ApiModelProperty(value = "换宿原因")
    private String reason;

    /**
     * 状态：0-待审核，1-已通过，2-已拒绝，3-已完成
     */
    @Column(name = "status")
    @ApiModelProperty(value = "状态：0-待审核，1-已通过，2-已拒绝，3-已完成")
    private Integer status;

    /**
     * 审核人ID
     */
    @Column(name = "reviewer_id")
    @ApiModelProperty(value = "审核人ID")
    private Long reviewerId;

    /**
     * 审核时间
     */
    @Column(name = "review_time")
    @ApiModelProperty(value = "审核时间")
    private LocalDateTime reviewTime;

    /**
     * 审核意见
     */
    @Column(name = "review_remark")
    @ApiModelProperty(value = "审核意见")
    private String reviewRemark;

    /**
     * 申请时间
     */
    @Column(name = "create_time")
    @ApiModelProperty(value = "申请时间")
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
