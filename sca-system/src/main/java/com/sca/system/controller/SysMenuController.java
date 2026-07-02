package com.sca.system.controller;

import lombok.RequiredArgsConstructor;
import com.sca.common.core.result.R;
import com.sca.system.entity.SysMenu;
import com.sca.system.service.SysMenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 菜单管理 Controller
 */
@RequiredArgsConstructor
@RestController@RequestMapping("/system/menu")
@Api(tags = "菜单管理")
public class SysMenuController {

    private final SysMenuService menuService;

    /**
     * 查询菜单树
     */
    @GetMapping("/tree")
    @ApiOperation("查询菜单树")
    public R<List<SysMenu>> tree() {
        return R.ok(menuService.buildMenuTree());
    }

    /**
     * 查询全部菜单（扁平列表）
     */
    @GetMapping("/list")
    @ApiOperation("查询全部菜单")
    public R<List<SysMenu>> list() {
        return R.ok(menuService.list());
    }

    /**
     * 根据ID查询菜单
     */
    @GetMapping("/{menuId}")
    @ApiOperation("查询菜单详情")
    public R<SysMenu> getInfo(@PathVariable Long menuId) {
        return R.ok(menuService.getById(menuId));
    }

    /**
     * 新增菜单
     */
    @PostMapping
    @ApiOperation("新增菜单")
    public R<Void> add(@RequestBody SysMenu menu) {
        menuService.save(menu);
        return R.ok();
    }

    /**
     * 修改菜单
     */
    @PutMapping
    @ApiOperation("修改菜单")
    public R<Void> update(@RequestBody SysMenu menu) {
        menuService.updateById(menu);
        return R.ok();
    }

    /**
     * 删除菜单
     */
    @DeleteMapping("/{menuId}")
    @ApiOperation("删除菜单")
    public R<Void> delete(@PathVariable Long menuId) {
        menuService.removeById(menuId);
        return R.ok();
    }
}
