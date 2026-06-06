package org.koko.mymalldemo1.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("pms_product")
public class Product implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String brandName;

    private String categoryName;

    private String productSn;

    private String name;

    private String subTitle;

    private String description;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer stock;

    private Integer stockAlert;

    private String unit;

    private String pic;

    private String pics;

    private Integer sale;

    private String keywords;

    private String tags;

    private String status;

    private Integer reviewCount;

    private Integer starCount;

    private Date createTime;

    private Date updateTime;

    private Integer deleted;
}