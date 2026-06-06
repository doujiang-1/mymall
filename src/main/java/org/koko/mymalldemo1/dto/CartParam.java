package org.koko.mymalldemo1.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("购物车参数")
public class CartParam {

    @ApiModelProperty(value = "购物车ID")
    private Long id;

    @ApiModelProperty(value = "商品ID", required = true)
    private Long productId;

    @ApiModelProperty(value = "数量", required = true)
    private Integer quantity;
}
