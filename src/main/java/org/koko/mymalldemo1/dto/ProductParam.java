package org.koko.mymalldemo1.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
@ApiModel("商品创建/更新参数")
public class ProductParam {

    @ApiModelProperty("商品ID（更新时需要）")
    private Long id;

    @ApiModelProperty(value = "商品名称", required = true)
    private String name;

    @ApiModelProperty("商品编号")
    private String productSn;

    @ApiModelProperty("分类名称")
    private String categoryName;

    @ApiModelProperty("品牌名称")
    private String brandName;

    @ApiModelProperty(value = "商品价格", required = true)
    private BigDecimal price;

    @ApiModelProperty("原价")
    private BigDecimal originalPrice;

    @ApiModelProperty("库存")
    private Integer stock;

    @ApiModelProperty("商品主图")
    private String pic;

    @ApiModelProperty("商品图片（JSON数组）")
    private String pics;

    @ApiModelProperty("商品副标题")
    private String subTitle;

    @ApiModelProperty("商品详细描述")
    private String description;

    @ApiModelProperty("单位")
    private String unit;

    @ApiModelProperty("关键词")
    private String keywords;

    @ApiModelProperty("标签")
    private String tags;

    @ApiModelProperty("商品状态：0-下架 1-上架")
    private String status;
}