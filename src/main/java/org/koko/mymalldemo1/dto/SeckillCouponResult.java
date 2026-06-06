package org.koko.mymalldemo1.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("秒杀优惠券结果")
public class SeckillCouponResult {

    @ApiModelProperty("返回码：1-成功，-1-已抢完，-2-已领取，-3-未开始，-4-已结束")
    private Integer code;

    @ApiModelProperty("返回消息")
    private String message;

    public static SeckillCouponResult success() {
        SeckillCouponResult result = new SeckillCouponResult();
        result.setCode(1);
        result.setMessage("抢券成功");
        return result;
    }

    public static SeckillCouponResult fail(Integer code, String message) {
        SeckillCouponResult result = new SeckillCouponResult();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}
