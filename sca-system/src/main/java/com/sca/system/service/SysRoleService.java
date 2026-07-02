package com.sca.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sca.common.core.result.PageResult;
import com.sca.system.entity.SysRole;

import java.util.List;

/**
 * 角色服务接口
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 分页查询角色
     */
    PageResult<SysRole> page(long pageNum, long pageSize, String roleName);

    /**
     * 分配菜单权限给角色
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    /**
     * 查询角色已分配的菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);
}
