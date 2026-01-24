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
 * 报修申请表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "repair")
@ApiModel(value = "Repair对象", description = "报修申请表")
public class Repair implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 报修ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "repair_id")
    @ApiModelProperty(value = "报修ID")
    private Long repairId;

    /**
     * 申请人ID
     */
    @Column(name = "user_id")
    @ApiModelProperty(value = "申请人ID")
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
     * 报修类型：1-水电，2-门窗，3-家具，4-网络，5-其他
     */
    @Column(name = "repair_type")
    @ApiModelProperty(value = "报修类型：1-水电，2-门窗，3-家具，4-网络，5-其他")
    private Integer repairType;

    /**
     * 报修标题
     */
    @Column(name = "title")
    @ApiModelProperty(value = "报修标题")
    private String title;

    /**
     * 问题描述
     */
    @Column(name = "description")
    @ApiModelProperty(value = "问题描述")
    private String description;

    /**
     * 图片URL（多个用逗号分隔）
     */
    @Column(name = "images")
    @ApiModelProperty(value = "图片URL")
    private String images;

    /**
     * 紧急程度：1-一般，2-紧急，3-非常紧急
     */
    @Column(name = "urgency")
    @ApiModelProperty(value = "紧急程度：1-一般，2-紧急，3-非常紧急")
    private Integer urgency;

    /**
     * 状态：0-待处理，1-处理中，2-已完成，3-已取消
     */
    @Column(name = "status")
    @ApiModelProperty(value = "状态：0-待处理，1-处理中，2-已完成，3-已取消")
    private Integer status;

    /**
     * 处理人ID
     */
    @Column(name = "handler_id")
    @ApiModelProperty(value = "处理人ID")
    private Long handlerId;

    /**
     * 开始处理时间
     */
    @Column(name = "handle_time")
    @ApiModelProperty(value = "开始处理时间")
    private LocalDateTime handleTime;

    /**
     * 完成时间
     */
    @Column(name = "complete_time")
    @ApiModelProperty(value = "完成时间")
    private LocalDateTime completeTime;

    /**
     * 处理结果说明
     */
    @Column(name = "handle_result")
    @ApiModelProperty(value = "处理结果说明")
    private String handleResult;

    /**
     * 满意度评分：1-5星
     */
    @Column(name = "rating")
    @ApiModelProperty(value = "满意度评分：1-5星")
    private Integer rating;

    /**
     * 评价内容
     */
    @Column(name = "rating_comment")
    @ApiModelProperty(value = "评价内容")
    private String ratingComment;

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
