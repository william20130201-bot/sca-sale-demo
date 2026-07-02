package com.sca.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sca.product.entity.ScaCategory;

import java.util.List;

/**
 * 商品分类服务接口
 */
public interface ScaCategoryService extends IService<ScaCategory> {

    /**
     * 构建分类树
     */
    List<ScaCategory> buildTree();
}
