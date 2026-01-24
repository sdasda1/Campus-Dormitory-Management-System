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
 * 宿舍评分表
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-01-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@Table(name = "room_score")
@ApiModel(value = "RoomScore对象", description = "宿舍评分表")
public class RoomScore implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 评分ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "score_id")
    @ApiModelProperty(value = "评分ID")
    private Long scoreId;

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
     * 检查日期
     */
    @Column(name = "check_date")
    @ApiModelProperty(value = "检查日期")
    private LocalDate checkDate;

    /**
     * 卫生评分（0-100）
     */
    @Column(name = "hygiene_score")
    @ApiModelProperty(value = "卫生评分（0-100）")
    private Integer hygieneScore;

    /**
     * 安全评分（0-100）
     */
    @Column(name = "safety_score")
    @ApiModelProperty(value = "安全评分（0-100）")
    private Integer safetyScore;

    /**
     * 纪律评分（0-100）
     */
    @Column(name = "discipline_score")
    @ApiModelProperty(value = "纪律评分（0-100）")
    private Integer disciplineScore;

    /**
     * 总分
     */
    @Column(name = "total_score")
    @ApiModelProperty(value = "总分")
    private Integer totalScore;

    /**
     * 等级：A/B/C/D
     */
    @Column(name = "grade")
    @ApiModelProperty(value = "等级：A/B/C/D")
    private String grade;

    /**
     * 检查人ID
     */
    @Column(name = "checker_id")
    @ApiModelProperty(value = "检查人ID")
    private Long checkerId;

    /**
     * 检查图片
     */
    @Column(name = "images")
    @ApiModelProperty(value = "检查图片")
    private String images;

    /**
     * 评语
     */
    @Column(name = "comment")
    @ApiModelProperty(value = "评语")
    private String comment;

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
