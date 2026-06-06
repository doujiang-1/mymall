package org.koko.mymalldemo1.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("oms_order")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 订单编号 */
    private String orderSn;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 订单总金额 */
    private BigDecimal totalAmount;

    /** 应付金额（优惠后） */
    private BigDecimal payAmount;

    /** 运费金额 */
    private BigDecimal freightAmount;

    /** 订单状态：0-待支付, 1-已支付, 2-已发货, 3-已完成, 4-已取消 */
    private Integer status;

    /** 支付方式：0-未支付, 1-支付宝, 2-微信 */
    private Integer payType;

    /** 订单备注 */
    private String note;

    /** 下单时间 */
    private Date createTime;

    /** 支付时间 */
    private Date payTime;

    /** 发货时间 */
    private Date deliveryTime;

    /** 完成时间 */
    private Date finishTime;

    /** 取消时间 */
    private Date cancelTime;

    /** 收货人姓名 */
    @TableField("recipient_name")
    private String receiverName;

    /** 收货人电话 */
    @TableField("recipient_phone")
    private String receiverPhone;

    /** 收货人地址 */
    @TableField("recipient_address")
    private String receiverAddress;
}