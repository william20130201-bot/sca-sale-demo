package com.sca.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sca.product.entity.ScaCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品分类 Mapper
 */
@Mapper
public interface ScaCategoryMapper extends BaseMapper<ScaCategory> {
}
