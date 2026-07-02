package com.sca.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sca.system.entity.SysDept;
import com.sca.system.mapper.SysDeptMapper;
import com.sca.system.service.SysDeptService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 部门服务实现
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public List<SysDept> buildDeptTree() {
        LambdaQueryWrapper<SysDept> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SysDept::getSort);
        List<SysDept> allDepts = this.list(wrapper);
        return buildTree(allDepts, 0L);
    }

    /**
     * 递归构建部门树
     */
    private List<SysDept> buildTree(List<SysDept> allDepts, Long parentId) {
        List<SysDept> tree = new ArrayList<>();
        for (SysDept dept : allDepts) {
            if (parentId.equals(dept.getParentId())) {
                tree.add(dept);
            }
        }
        return tree;
    }
}
