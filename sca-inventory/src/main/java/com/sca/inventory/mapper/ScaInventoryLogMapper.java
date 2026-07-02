package com.sca.inventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sca.inventory.entity.ScaInventoryLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 库存变动日志 Mapper
 */
@Mapper
public interface ScaInventoryLogMapper extends BaseMapper<ScaInventoryLog> {
}
