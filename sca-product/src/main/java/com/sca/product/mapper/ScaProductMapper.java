package com.sca.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sca.product.entity.ScaProduct;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品 Mapper
 */
@Mapper
public interface ScaProductMapper extends BaseMapper<ScaProduct> {
}
