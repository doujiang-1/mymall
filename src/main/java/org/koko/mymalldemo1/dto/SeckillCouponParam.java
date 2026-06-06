package org.koko.mymalldemo1.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@ApiModel("秒杀优惠券参数")
public class SeckillCouponParam {

    @ApiModelProperty("优惠券名称")
    private String name;

    @ApiModelProperty("类型：1-满减券 2-折扣券 3-无门槛券")
    private Integer type;

    @ApiModelProperty("使用门槛金额")
    private BigDecimal minAmount;

    @ApiModelProperty("减免金额")
    private BigDecimal discountAmount;

    @ApiModelProperty("折扣率")
    private BigDecimal discountRate;

    @ApiModelProperty("最高减免金额")
    private BigDecimal maxDiscount;

    @ApiModelProperty("发放总数")
    private Integer totalCount;

    @ApiModelProperty("每人限领数量")
    private Integer perLimit;

    @ApiModelProperty("开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;

    @ApiModelProperty("结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date endTime;

    @ApiModelProperty("秒杀开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date seckillStartTime;

    @ApiModelProperty("秒杀结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date seckillEndTime;

    @ApiModelProperty("秒杀状态：0-未开始 1-进行中 2-已结束")
    private Integer seckillStatus;
}
