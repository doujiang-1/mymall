package org.koko.mymalldemo1.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("sms_coupon")
public class Coupon implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 优惠券名称 */
    private String name;

    /** 优惠券码 */
    private String code;

    /** 类型：1-满减券 2-折扣券 3-无门槛券 */
    private Integer type;

    /** 使用门槛：最低消费金额 */
    private BigDecimal minAmount;

    /** 减免金额 */
    private BigDecimal discountAmount;

    /** 折扣率 */
    private BigDecimal discountRate;

    /** 最高减免金额 */
    private BigDecimal maxDiscount;

    /** 发放总数 */
    private Integer totalCount;

    /** 剩余数量 */
    private Integer remainCount;

    /** 每人限领数量 */
    private Integer perLimit;

    /** 开始时间 */
    private Date startTime;

    /** 结束时间 */
    private Date endTime;

    /** 使用时间限制 */
    private Date useTime;

    /** 使用类型：0-全场通用 1-指定分类 2-指定商品 */
    private Integer useType;

    /** 使用范围（JSON） */
    private String useRangeJson;

    /** 状态：0-未发布 1-已发布 2-已作废 */
    private Integer status;

    /** 秒杀开始时间 */
    private Date seckillStartTime;

    /** 秒杀结束时间 */
    private Date seckillEndTime;

    /** 秒杀状态：0-未开始 1-进行中 2-已结束 */
    private Integer seckillStatus;

    /** 乐观锁版本号 */
    private Integer version;

    private Date createTime;

    private Date updateTime;

    private Integer deleted;
}
