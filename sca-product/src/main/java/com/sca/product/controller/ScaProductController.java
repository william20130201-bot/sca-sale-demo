package com.sca.product.controller;

import lombok.RequiredArgsConstructor;
import com.sca.api.dto.ProductDTO;
import com.sca.common.core.result.PageResult;
import com.sca.common.core.result.R;
import com.sca.product.entity.ScaProduct;
import com.sca.product.service.ScaProductService;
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
 * 商品管理 Controller
 */
@RequiredArgsConstructor
@RestController@RequestMapping("/product")
@Api(tags = "商品管理")
public class ScaProductController {

    private final ScaProductService productService;

    /**
     * 分页查询商品
     */
    @GetMapping("/list")
    @ApiOperation("分页查询商品")
    public R<PageResult<ScaProduct>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        return R.ok(productService.page(pageNum, pageSize, name, categoryId, status));
    }

    /**
     * 根据ID查询商品
     */
    @GetMapping("/{id}")
    @ApiOperation("查询商品详情")
    public R<ScaProduct> getInfo(@PathVariable Long id) {
        return R.ok(productService.getById(id));
    }

    /**
     * 新增商品
     */
    @PostMapping
    @ApiOperation("新增商品")
    public R<Void> add(@RequestBody ScaProduct product) {
        productService.add(product);
        return R.ok();
    }

    /**
     * 修改商品
     */
    @PutMapping
    @ApiOperation("修改商品")
    public R<Void> update(@RequestBody ScaProduct product) {
        productService.update(product);
        return R.ok();
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除商品")
    public R<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return R.ok();
    }

    /**
     * 上架
     */
    @PutMapping("/onShelf/{id}")
    @ApiOperation("上架")
    public R<Void> onShelf(@PathVariable Long id) {
        productService.onShelf(id);
        return R.ok();
    }

    /**
     * 下架
     */
    @PutMapping("/offShelf/{id}")
    @ApiOperation("下架")
    public R<Void> offShelf(@PathVariable Long id) {
        productService.offShelf(id);
        return R.ok();
    }

    /**
     * 内部接口：根据ID查询商品（供 Feign 调用）
     */
    @GetMapping("/inner/getById/{id}")
    @ApiOperation("内部接口：查询商品信息")
    public R<ProductDTO> innerGetById(@PathVariable("id") Long id) {
        return R.ok(productService.innerGetById(id));
    }
}
