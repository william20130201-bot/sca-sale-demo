package com.sca.system.controller;

import lombok.RequiredArgsConstructor;
import com.sca.common.core.result.R;
import com.sca.system.entity.SysDept;
import com.sca.system.service.SysDeptService;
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
 * 部门管理 Controller
 */
@RequiredArgsConstructor
@RestController@RequestMapping("/system/dept")
@Api(tags = "部门管理")
public class SysDeptController {

    private final SysDeptService deptService;

    /**
     * 查询部门树
     */
    @GetMapping("/tree")
    @ApiOperation("查询部门树")
    public R<List<SysDept>> tree() {
        return R.ok(deptService.buildDeptTree());
    }

    /**
     * 查询全部部门
     */
    @GetMapping("/list")
    @ApiOperation("查询全部部门")
    public R<List<SysDept>> list() {
        return R.ok(deptService.list());
    }

    /**
     * 根据ID查询部门
     */
    @GetMapping("/{deptId}")
    @ApiOperation("查询部门详情")
    public R<SysDept> getInfo(@PathVariable Long deptId) {
        return R.ok(deptService.getById(deptId));
    }

    /**
     * 新增部门
     */
    @PostMapping
    @ApiOperation("新增部门")
    public R<Void> add(@RequestBody SysDept dept) {
        deptService.save(dept);
        return R.ok();
    }

    /**
     * 修改部门
     */
    @PutMapping
    @ApiOperation("修改部门")
    public R<Void> update(@RequestBody SysDept dept) {
        deptService.updateById(dept);
        return R.ok();
    }

    /**
     * 删除部门
     */
    @DeleteMapping("/{deptId}")
    @ApiOperation("删除部门")
    public R<Void> delete(@PathVariable Long deptId) {
        deptService.removeById(deptId);
        return R.ok();
    }
}
