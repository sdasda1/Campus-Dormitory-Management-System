package com.coding.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 用户信息VO
 *
 * @author ypl
 * @since 2025-01-23
 */
@Data
public class UserVO {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("真实姓名")
    private String realName;

    @ApiModelProperty("学号")
    private String studentNo;

    @ApiModelProperty("手机号")
    private String phone;

    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("性别：1-男，2-女")
    private Integer gender;

    @ApiModelProperty("角色：1-学生，2-宿管员，3-管理员")
    private Integer role;

    @ApiModelProperty("头像URL")
    private String avatar;

    @ApiModelProperty("状态：1-正常，0-禁用")
    private Integer status;
}

