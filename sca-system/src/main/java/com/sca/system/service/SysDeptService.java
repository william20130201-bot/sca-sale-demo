package com.sca.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sca.system.entity.SysDept;

import java.util.List;

/**
 * 部门服务接口
 */
public interface SysDeptService extends IService<SysDept> {

    /**
     * 构建部门树
     */
    List<SysDept> buildDeptTree();
}
