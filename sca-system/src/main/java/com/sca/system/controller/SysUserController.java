package com.sca.system.controller;

import lombok.RequiredArgsConstructor;
import com.sca.api.dto.LoginUserDTO;
import com.sca.common.core.result.PageResult;
import com.sca.common.core.result.R;
import com.sca.system.entity.SysUser;
import com.sca.system.service.SysUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户管理 Controller
 */
@RequiredArgsConstructor
@RestController@RequestMapping("/system/user")
@Api(tags = "用户管理")
public class SysUserController {

    private final SysUserService userService;

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    @ApiOperation("分页查询用户")
    public R<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Integer status) {
        return R.ok(userService.page(pageNum, pageSize, username, phone, status));
    }

    /**
     * 根据ID查询用户详情
     */
    @GetMapping("/{userId}")
    @ApiOperation("查询用户详情")
    public R<SysUser> getInfo(@PathVariable Long userId) {
        return R.ok(userService.getById(userId));
    }

    /**
     * 新增用户
     */
    @PostMapping
    @ApiOperation("新增用户")
    public R<Void> add(@RequestBody SysUser user) {
        userService.add(user);
        return R.ok();
    }

    /**
     * 修改用户
     */
    @PutMapping
    @ApiOperation("修改用户")
    public R<Void> update(@RequestBody SysUser user) {
        userService.update(user);
        return R.ok();
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{userId}")
    @ApiOperation("删除用户")
    public R<Void> delete(@PathVariable Long userId) {
        userService.delete(userId);
        return R.ok();
    }

    /**
     * 重置密码
     */
    @PutMapping("/resetPwd")
    @ApiOperation("重置密码")
    public R<Void> resetPwd(@RequestParam Long userId, @RequestParam String password) {
        userService.resetPwd(userId, password);
        return R.ok();
    }

    /**
     * 修改用户状态
     */
    @PutMapping("/changeStatus")
    @ApiOperation("修改用户状态")
    public R<Void> changeStatus(@RequestParam Long userId, @RequestParam Integer status) {
        userService.changeStatus(userId, status);
        return R.ok();
    }

    /**
     * 根据用户ID获取用户信息（给Gateway调用）
     */
    @GetMapping("/info/{userId}")
    @ApiOperation("获取用户信息")
    public R<LoginUserDTO> getUserInfo(@PathVariable Long userId) {
        return R.ok(userService.getInfo(userId));  // 调用Service的getInfo方法（不是getUserInfo）
    }

    // ==================== 内部接口（供认证服务通过 Feign 调用，不经过网关鉴权） ====================

    /**
     * 根据用户名查询用户信息（含密码、权限、角色）
     */
    @GetMapping("/inner/getByUsername/{username}")
    @ApiOperation("内部接口：根据用户名查询用户信息")
    public R<LoginUserDTO> getByUsername(@PathVariable("username") String username) {
        return R.ok(userService.getByUsername(username));
    }

    /**
     * 根据用户ID查询用户信息（内部接口）
     */
    @GetMapping("/inner/getInfo/{userId}")
    @ApiOperation("内部接口：根据用户ID查询用户信息")
    public R<LoginUserDTO> getInnerInfo(@PathVariable("userId") Long userId) {
        return R.ok(userService.getInfo(userId));
    }
}