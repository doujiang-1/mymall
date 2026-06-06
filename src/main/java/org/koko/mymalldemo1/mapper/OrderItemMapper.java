package org.koko.mymalldemo1.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.koko.mymalldemo1.model.OrderItem;

import java.util.List;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

    @Select("SELECT * FROM oms_order_item WHERE order_sn = #{orderSn}")
    List<OrderItem> findByOrderSn(String orderSn);

    @Select("SELECT * FROM oms_order_item WHERE id = #{id}")
    OrderItem findById(Long id);
}