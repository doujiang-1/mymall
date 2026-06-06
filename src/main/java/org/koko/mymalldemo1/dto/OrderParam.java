package org.koko.mymalldemo1.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("结算参数")
public class OrderParam {

    @ApiModelProperty(value = "购物车ID列表", required = true)
    private List<Long> cartIds;

    @ApiModelProperty("收货地址ID")
    private Long addressId;

    @ApiModelProperty("备注")
    private String note;
}