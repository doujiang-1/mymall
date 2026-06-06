package org.koko.mymalldemo1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;
import org.koko.mymalldemo1.model.Coupon;

@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {

    /**
     * 乐观锁扣减库存
     * @return 影响行数，0表示扣减失败（库存不足或版本冲突）
     */
    @Update("UPDATE sms_coupon SET " +
            "remain_count = remain_count - 1, " +
            "version = version + 1 " +
            "WHERE id = #{id} AND remain_count > 0 AND version = #{version}")
    int decrementStock(@Param("id") Long id, @Param("version") Integer version);

    /**
     * 回退库存（扣减失败时调用）
     */
    @Update("UPDATE sms_coupon SET " +
            "remain_count = remain_count + 1, " +
            "version = version + 1 " +
            "WHERE id = #{id}")
    int incrementStock(@Param("id") Long id);
}
