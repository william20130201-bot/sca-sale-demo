package com.sca.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * 登录用户 DTO
 * 认证服务通过 Feign 调用系统服务获取用户信息
 */
@Data
public class LoginUserDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;
    /** 用户名 */
    private String username;
    /** 密码（BCrypt 加密后的密文） */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 部门ID */
    private Long deptId;
    /** 状态：0 正常，1 禁用 */
    private Integer status;
    /** 权限标识集合 */
    private Set<String> permissions;
    /** 角色标识集合 */
    private Set<String> roles;
}
