package org.koko.mymalldemo1.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@TableName("oms_order_item")
public class OrderItem implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long orderId;

    private String orderSn;

    private Long productId;

    private String productName;

    private String productPic;

    private Long skuId;

    private String skuName;

    private BigDecimal price;

    private Integer quantity;

    private BigDecimal subtotal;

    /** 原始购物车ID（临时字段，不入库） */
    @TableField(exist = false)
    private Long cartId;
}