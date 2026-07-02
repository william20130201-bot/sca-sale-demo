package com.sca.auth.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Set;

/**
 * 登录成功返回结果
 */
@Data
@ApiModel("登录返回结果")
public class LoginVO {

    @ApiModelProperty("访问令牌")
    private String token;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("用户名")
    private String username;

    @ApiModelProperty("昵称")
    private String nickname;

    @ApiModelProperty("角色标识集合")
    private Set<String> roles;

    @ApiModelProperty("权限标识集合")
    private Set<String> permissions;
}
