package com.sca.common.security;

import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * 登录用户信息
 * 封装从 token 中解析出的用户信息
 */
@Data
public class LoginUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户ID */
    private Long userId;
    /** 用户名 */
    private String username;
    /** 昵称 */
    private String nickname;
    /** 部门ID */
    private Long deptId;
    /** 权限标识集合 */
    private Set<String> permissions;
    /** 角色标识集合 */
    private Set<String> roles;
}
