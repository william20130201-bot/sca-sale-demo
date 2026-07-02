package com.sca.system.controller;

import lombok.RequiredArgsConstructor;
import com.sca.common.core.result.PageResult;
import com.sca.common.core.result.R;
import com.sca.system.entity.SysRole;
import com.sca.system.service.SysRoleService;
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

import java.util.List;

/**
 * 角色管理 Controller
 */
@RequiredArgsConstructor
@RestController@RequestMapping("/system/role")
@Api(tags = "角色管理")
public class SysRoleController {

    private final SysRoleService roleService;

    /**
     * 分页查询角色
     */
    @GetMapping("/list")
    @ApiOperation("分页查询角色")
    public R<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String roleName) {
        return R.ok(roleService.page(pageNum, pageSize, roleName));
    }

    /**
     * 查询全部角色（下拉选择用）
     */
    @GetMapping("/all")
    @ApiOperation("查询全部角色")
    public R<List<SysRole>> all() {
        return R.ok(roleService.list());
    }

    /**
     * 根据ID查询角色
     */
    @GetMapping("/{roleId}")
    @ApiOperation("查询角色详情")
    public R<SysRole> getInfo(@PathVariable Long roleId) {
        return R.ok(roleService.getById(roleId));
    }

    /**
     * 新增角色
     */
    @PostMapping
    @ApiOperation("新增角色")
    public R<Void> add(@RequestBody SysRole role) {
        roleService.save(role);
        return R.ok();
    }

    /**
     * 修改角色
     */
    @PutMapping
    @ApiOperation("修改角色")
    public R<Void> update(@RequestBody SysRole role) {
        roleService.updateById(role);
        return R.ok();
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{roleId}")
    @ApiOperation("删除角色")
    public R<Void> delete(@PathVariable Long roleId) {
        roleService.removeById(roleId);
        return R.ok();
    }

    /**
     * 分配菜单权限给角色
     */
    @PutMapping("/assignMenus")
    @ApiOperation("分配菜单权限")
    public R<Void> assignMenus(@RequestParam Long roleId, @RequestBody List<Long> menuIds) {
        roleService.assignMenus(roleId, menuIds);
        return R.ok();
    }

    /**
     * 查询角色已分配的菜单ID列表
     */
    @GetMapping("/menuIds/{roleId}")
    @ApiOperation("查询角色已分配的菜单ID")
    public R<List<Long>> getMenuIds(@PathVariable Long roleId) {
        return R.ok(roleService.getMenuIdsByRoleId(roleId));
    }
}
