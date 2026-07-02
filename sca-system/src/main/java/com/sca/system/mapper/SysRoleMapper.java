package com.sca.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sca.system.entity.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色 Mapper
 */
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /**
     * 根据用户ID查询角色标识列表
     */
    List<String> selectRoleKeysByUserId(@Param("userId") Long userId);
}
