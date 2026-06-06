package org.koko.mymalldemo1.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("购物车批量删除参数")
public class CartBatchDeleteParam {

    @ApiModelProperty(value = "购物车ID列表", required = true)
    private List<Long> ids;
}