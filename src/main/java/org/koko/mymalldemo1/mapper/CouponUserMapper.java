package org.koko.mymalldemo1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.koko.mymalldemo1.model.CouponUser;

import java.util.List;

@Mapper
public interface CouponUserMapper extends BaseMapper<CouponUser> {

    /**
     * 检查用户是否已领取过该优惠券
     */
    @Select("SELECT COUNT(*) FROM sms_coupon_user " +
            "WHERE coupon_id = #{couponId} AND user_id = #{userId} AND deleted = 0")
    int countByUserIdAndCouponId(@Param("couponId") Long couponId, @Param("userId") Long userId);

    /**
     * 查询用户的所有优惠券
     */
    @Select("SELECT * FROM sms_coupon_user WHERE user_id = #{userId} AND deleted = 0 ORDER BY receive_time DESC")
    List<CouponUser> findByUserId(Long userId);
}
