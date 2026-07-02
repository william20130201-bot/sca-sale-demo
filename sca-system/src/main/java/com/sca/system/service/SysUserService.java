package com.sca.system.service;

import com.sca.api.dto.LoginUserDTO;
import com.sca.common.core.result.PageResult;
import com.sca.system.entity.SysUser;

/**
 * 用户服务接口
 */
public interface SysUserService {

    /**
     * 根据用户名查询用户信息（含权限、角色），供认证服务调用
     */
    LoginUserDTO getByUsername(String username);

    /**
     * 根据用户ID查询用户信息（含权限、角色）
     */
    LoginUserDTO getInfo(Long userId);

    /**
     * 分页查询用户
     */
    PageResult<SysUser> page(long pageNum, long pageSize, String username, String phone, Integer status);

    /**
     * 根据ID查询用户
     */
    SysUser getById(Long userId);

    /**
     * 新增用户
     */
    void add(SysUser user);

    /**
     * 修改用户
     */
    void update(SysUser user);

    /**
     * 删除用户
     */
    void delete(Long userId);

    /**
     * 重置密码
     */
    void resetPwd(Long userId, String password);

    /**
     * 修改状态
     */
    void changeStatus(Long userId, Integer status);
}
