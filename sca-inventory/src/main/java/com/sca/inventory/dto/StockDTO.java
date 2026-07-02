package com.sca.inventory.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 入库/出库请求参数
 */
@Data
@ApiModel("入库/出库参数")
public class StockDTO {

    @NotNull(message = "商品ID不能为空")
    @ApiModelProperty("商品ID")
    private Long productId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    @ApiModelProperty("数量")
    private Integer quantity;

    @ApiModelProperty("操作人")
    private String operator;

    @ApiModelProperty("备注")
    private String remark;
}
