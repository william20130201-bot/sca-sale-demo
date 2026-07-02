package com.sca.inventory.controller;

import lombok.RequiredArgsConstructor;
import com.sca.common.core.result.PageResult;
import com.sca.common.core.result.R;
import com.sca.common.core.utils.Constants;
import com.sca.inventory.dto.StockDTO;
import com.sca.inventory.entity.ScaInventory;
import com.sca.inventory.entity.ScaInventoryLog;
import com.sca.inventory.service.ScaInventoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

/**
 * 库存管理 Controller
 */
@RequiredArgsConstructor
@RestController@RequestMapping("/inventory")
@Api(tags = "库存管理")
public class ScaInventoryController {

    private final ScaInventoryService inventoryService;

    /**
     * 分页查询库存
     */
    @GetMapping("/list")
    @ApiOperation("分页查询库存")
    public R<PageResult<ScaInventory>> list(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) String productName) {
        return R.ok(inventoryService.page(pageNum, pageSize, productName));
    }

    /**
     * 根据商品ID查询库存
     */
    @GetMapping("/product/{productId}")
    @ApiOperation("根据商品ID查询库存")
    public R<ScaInventory> getByProductId(@PathVariable Long productId) {
        return R.ok(inventoryService.getByProductId(productId));
    }

    /**
     * 入库
     */
    @PostMapping("/stockIn")
    @ApiOperation("入库")
    public R<Void> stockIn(@RequestBody @Valid StockDTO dto, HttpServletRequest request) {
        // 从网关透传的请求头中获取操作人
        fillOperator(dto, request);
        inventoryService.stockIn(dto);
        return R.ok();
    }

    /**
     * 出库
     */
    @PostMapping("/stockOut")
    @ApiOperation("出库")
    public R<Void> stockOut(@RequestBody @Valid StockDTO dto, HttpServletRequest request) {
        fillOperator(dto, request);
        inventoryService.stockOut(dto);
        return R.ok();
    }

    /**
     * 分页查询库存变动日志
     */
    @GetMapping("/log/list")
    @ApiOperation("分页查询库存变动日志")
    public R<PageResult<ScaInventoryLog>> logList(
            @RequestParam(defaultValue = "1") long pageNum,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) Integer type) {
        return R.ok(inventoryService.logPage(pageNum, pageSize, productId, type));
    }

    /**
     * 填充操作人（若 DTO 未传则从请求头获取）
     */
    private void fillOperator(StockDTO dto, HttpServletRequest request) {
        if (dto.getOperator() == null || dto.getOperator().isEmpty()) {
            String username = request.getHeader(Constants.HEADER_USERNAME);
            if (username != null) {
                dto.setOperator(username);
            }
        }
    }
}
