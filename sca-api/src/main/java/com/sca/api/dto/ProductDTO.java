package com.sca.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品 DTO
 * 用于服务间调用的商品信息传输
 */
@Data
public class ProductDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品ID */
    private Long id;
    /** 商品名称 */
    private String name;
    /** 商品编码 */
    private String code;
    /** 价格 */
    private BigDecimal price;
    /** 状态：0 上架，1 下架 */
    private Integer status;
}
