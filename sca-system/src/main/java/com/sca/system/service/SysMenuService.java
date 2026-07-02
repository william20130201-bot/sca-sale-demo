package com.sca.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sca.system.entity.SysMenu;

import java.util.List;

/**
 * 菜单服务接口
 */
public interface SysMenuService extends IService<SysMenu> {

    /**
     * 构建菜单树
     */
    List<SysMenu> buildMenuTree();
}
