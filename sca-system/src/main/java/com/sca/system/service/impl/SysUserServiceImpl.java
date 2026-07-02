package com.sca.system.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sca.api.dto.LoginUserDTO;
import com.sca.common.core.exception.BusinessException;
import com.sca.common.core.result.PageResult;
import com.sca.system.entity.SysUser;
import com.sca.system.entity.SysUserRole;
import com.sca.system.mapper.SysMenuMapper;
import com.sca.system.mapper.SysRoleMapper;
import com.sca.system.mapper.SysUserMapper;
import com.sca.system.mapper.SysUserRoleMapper;
import com.sca.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

/**
 * 用户服务实现
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class SysUserServiceImpl implements SysUserService {

    private final SysUserMapper userMapper;

    private final SysRoleMapper roleMapper;

    private final SysMenuMapper menuMapper;

    private final SysUserRoleMapper userRoleMapper;

    /**
     * 根据用户名查询用户信息（供认证服务调用）
     */
    @Override
    public LoginUserDTO getByUsername(String username) {
        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            return null;
        }
        return buildLoginUserDTO(user);
    }

    /**
     * 根据用户ID查询用户信息
     */
    @Override
    public LoginUserDTO getInfo(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        return buildLoginUserDTO(user);
    }

    /**
     * 组装登录用户信息（含角色、权限）
     */
    private LoginUserDTO buildLoginUserDTO(SysUser user) {
        LoginUserDTO dto = new LoginUserDTO();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setPassword(user.getPassword());
        dto.setNickname(user.getNickname());
        dto.setDeptId(user.getDeptId());
        dto.setStatus(user.getStatus());
        // 查询角色标识
        List<String> roles = roleMapper.selectRoleKeysByUserId(user.getUserId());
        dto.setRoles(new HashSet<>(roles));
        // 查询权限标识
        List<String> perms = menuMapper.selectPermsByUserId(user.getUserId());
        dto.setPermissions(new HashSet<>(perms));
        return dto;
    }

    /**
     * 分页查询用户
     */
    @Override
    public PageResult<SysUser> page(long pageNum, long pageSize, String username, String phone, Integer status) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(username), SysUser::getUsername, username);
        wrapper.like(StrUtil.isNotBlank(phone), SysUser::getPhone, phone);
        wrapper.eq(status != null, SysUser::getStatus, status);
        wrapper.orderByDesc(SysUser::getUserId);
        userMapper.selectPage(page, wrapper);
        // 清空密码，避免泄露
        page.getRecords().forEach(u -> u.setPassword(null));
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    /**
     * 根据ID查询用户
     */
    @Override
    public SysUser getById(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    /**
     * 新增用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(SysUser user) {
        // 校验用户名唯一
        SysUser existing = userMapper.selectByUsername(user.getUsername());
        if (existing != null) {
            throw new BusinessException("用户名已存在");
        }
        // BCrypt 加密密码
        user.setPassword(BCrypt.hashpw(user.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(0);
        }
        userMapper.insert(user);
        // 保存用户-角色关联
        saveUserRoles(user.getUserId(), user.getRoleIds());
    }

    /**
     * 修改用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysUser user) {
        // 不在此处更新密码
        user.setPassword(null);
        userMapper.updateById(user);
        // 重新关联角色
        if (user.getRoleIds() != null) {
            // 先删除旧关联
            LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUserRole::getUserId, user.getUserId());
            userRoleMapper.delete(wrapper);
            // 再插入新关联
            saveUserRoles(user.getUserId(), user.getRoleIds());
        }
    }

    /**
     * 删除用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long userId) {
        userMapper.deleteById(userId);
        // 删除用户-角色关联
        LambdaQueryWrapper<SysUserRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUserRole::getUserId, userId);
        userRoleMapper.delete(wrapper);
    }

    /**
     * 重置密码
     */
    @Override
    public void resetPwd(Long userId, String password) {
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setPassword(BCrypt.hashpw(password));
        userMapper.updateById(user);
    }

    /**
     * 修改状态
     */
    @Override
    public void changeStatus(Long userId, Integer status) {
        SysUser user = new SysUser();
        user.setUserId(userId);
        user.setStatus(status);
        userMapper.updateById(user);
    }

    /**
     * 保存用户-角色关联
     */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleMapper.insert(ur);
        }
    }
}
