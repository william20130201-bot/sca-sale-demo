package com.sca.product.controller;

import lombok.RequiredArgsConstructor;
import com.sca.common.core.result.R;
import com.sca.product.entity.ScaCategory;
import com.sca.product.service.ScaCategoryService;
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
 * 商品分类管理 Controller
 */
@RequiredArgsConstructor
@RestController@RequestMapping("/product/category")
@Api(tags = "商品分类管理")
public class ScaCategoryController {

    private final ScaCategoryService categoryService;

    /**
     * 查询分类树
     */
    @GetMapping("/tree")
    @ApiOperation("查询分类树")
    public R<List<ScaCategory>> tree() {
        return R.ok(categoryService.buildTree());
    }

    /**
     * 查询全部分类
     */
    @GetMapping("/list")
    @ApiOperation("查询全部分类")
    public R<List<ScaCategory>> list() {
        return R.ok(categoryService.list());
    }

    /**
     * 根据ID查询分类
     */
    @GetMapping("/{id}")
    @ApiOperation("查询分类详情")
    public R<ScaCategory> getInfo(@PathVariable Long id) {
        return R.ok(categoryService.getById(id));
    }

    /**
     * 新增分类
     */
    @PostMapping
    @ApiOperation("新增分类")
    public R<Void> add(@RequestBody ScaCategory category) {
        categoryService.save(category);
        return R.ok();
    }

    /**
     * 修改分类
     */
    @PutMapping
    @ApiOperation("修改分类")
    public R<Void> update(@RequestBody ScaCategory category) {
        categoryService.updateById(category);
        return R.ok();
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除分类")
    public R<Void> delete(@PathVariable Long id) {
        categoryService.removeById(id);
        return R.ok();
    }
}
