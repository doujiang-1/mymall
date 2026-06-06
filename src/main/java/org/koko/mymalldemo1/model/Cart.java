package org.koko.mymalldemo1.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("cms_cart")
public class Cart implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String username;

    private Long productId;

    private Long skuId;

    private String productName;

    private String productPic;

    private BigDecimal price;

    private Integer quantity;

    private String specItems;

    private Integer checked = 1;

    private Date createTime;

    private Date updateTime;

    private Integer deleted = 0;
}