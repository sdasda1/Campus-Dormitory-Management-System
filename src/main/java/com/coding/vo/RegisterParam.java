package com.coding.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 注册参数
 *
 * @author ypl
 * @since 2025-01-23
 */
@Data
public class RegisterParam {

    @NotBlank(message = "用户名不能为空")
    @Length(min = 1, max = 50, message = "用户名长度限制1~50")
    @ApiModelProperty(value = "用户名", required = true)
    private String username;

    @NotBlank(message = "密码不能为空")
    @Length(min = 6, max = 32, message = "密码长度限制6~32")
    @ApiModelProperty(value = "密码", required = true)
    private String password;

    @NotBlank(message = "真实姓名不能为空")
    @ApiModelProperty(value = "真实姓名", required = true)
    private String realName;

    @ApiModelProperty("学号")
    private String studentNo;

    @ApiModelProperty("手机号")
    private String phone;

    @Email(message = "邮箱格式不正确")
    @ApiModelProperty("邮箱")
    private String email;

    @ApiModelProperty("性别：1-男，2-女")
    private Integer gender;

    @NotNull(message = "角色不能为空")
    @ApiModelProperty(value = "角色：1-学生，2-宿管员，3-管理员", required = true)
    private Integer role;
}

