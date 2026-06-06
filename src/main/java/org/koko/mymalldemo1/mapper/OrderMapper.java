package org.koko.mymalldemo1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.koko.mymalldemo1.model.Order;

import java.util.List;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Results({
        @Result(column = "recipient_name", property = "receiverName"),
        @Result(column = "recipient_phone", property = "receiverPhone"),
        @Result(column = "recipient_address", property = "receiverAddress"),
    })
    @Select("SELECT * FROM oms_order WHERE order_sn = #{orderSn}")
    Order findByOrderSn(@Param("orderSn") String orderSn);

    @Results({
        @Result(column = "recipient_name", property = "receiverName"),
        @Result(column = "recipient_phone", property = "receiverPhone"),
        @Result(column = "recipient_address", property = "receiverAddress"),
    })
    @Select("SELECT * FROM oms_order WHERE user_id = #{userId} ORDER BY create_time DESC")
    List<Order> findByUserId(@Param("userId") Long userId);
}