package com.sca.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sca.inventory.entity.ScaInventory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存 Mapper
 */
@Mapper
public interface ScaInventoryMapper extends BaseMapper<ScaInventory> {
}
