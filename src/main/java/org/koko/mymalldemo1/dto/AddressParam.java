package org.koko.mymalldemo1.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("收货地址参数")
public class AddressParam {

    @ApiModelProperty(value = "收货人姓名", required = true)
    private String recipientName;

    @ApiModelProperty(value = "联系电话", required = true)
    private String phone;

    @ApiModelProperty(value = "省", required = true)
    private String province;

    @ApiModelProperty(value = "市", required = true)
    private String city;

    @ApiModelProperty(value = "区/县", required = true)
    private String district;

    @ApiModelProperty(value = "详细地址", required = true)
    private String detailAddress;

    @ApiModelProperty("邮政编码")
    private String postalCode;

    @ApiModelProperty("是否默认（0-否 1-是）")
    private Integer isDefault;
}