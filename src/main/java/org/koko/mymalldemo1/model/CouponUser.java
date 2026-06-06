package org.koko.mymalldemo1.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("sms_coupon_user")
public class CouponUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 优惠券ID */
    private Long couponId;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 优惠券码 */
    private String couponCode;

    /** 使用的订单ID */
    private Long orderId;

    /** 状态：0-未使用 1-已使用 2-已过期 */
    private Integer status;

    /** 领取时间 */
    private Date receiveTime;

    /** 使用时间 */
    private Date useTime;

    private Date createTime;

    private Date updateTime;

    private Integer deleted;
}
