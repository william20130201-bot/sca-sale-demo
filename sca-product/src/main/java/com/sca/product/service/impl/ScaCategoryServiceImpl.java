package com.sca.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sca.product.entity.ScaCategory;
import com.sca.product.mapper.ScaCategoryMapper;
import com.sca.product.service.ScaCategoryService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品分类服务实现
 */
@Service
public class ScaCategoryServiceImpl extends ServiceImpl<ScaCategoryMapper, ScaCategory> implements ScaCategoryService {

    @Override
    public List<ScaCategory> buildTree() {
        LambdaQueryWrapper<ScaCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(ScaCategory::getSort);
        List<ScaCategory> all = this.list(wrapper);
        return buildTree(all, 0L);
    }

    /**
     * 递归构建分类树
     */
    private List<ScaCategory> buildTree(List<ScaCategory> all, Long parentId) {
        List<ScaCategory> tree = new ArrayList<>();
        for (ScaCategory category : all) {
            if (parentId.equals(category.getParentId())) {
                tree.add(category);
            }
        }
        return tree;
    }
}
