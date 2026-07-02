package com.sca.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sca.system.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户 Mapper
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据用户名查询用户
     */
    SysUser selectByUsername(String username);
}
